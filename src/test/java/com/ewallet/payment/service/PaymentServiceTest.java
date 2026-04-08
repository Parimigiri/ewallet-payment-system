package com.ewallet.payment.service;

import com.ewallet.payment.audit.AuditService;
import com.ewallet.payment.config.CurrencyValidator;
import com.ewallet.payment.config.WalletFeeConfig;
import com.ewallet.payment.dto.request.PaymentRequest;
import com.ewallet.payment.dto.response.TransactionResponse;
import com.ewallet.payment.entity.*;
import com.ewallet.payment.exception.InsufficientBalanceException;
import com.ewallet.payment.exception.InvalidCurrencyException;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.notification.NotificationService;
import com.ewallet.payment.repository.*;
import com.ewallet.payment.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PaymentServiceImpl — covers the full HCL payment lifecycle.
 *
 * Each test mocks all dependencies so no real DB or Spring context is needed.
 * Tests are fast (< 1ms each) and 100% deterministic.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Unit Tests — HCL Spec")
class PaymentServiceTest {

    @Mock private WalletRepository            walletRepository;
    @Mock private MerchantRepository          merchantRepository;
    @Mock private TransactionRepository       transactionRepository;
    @Mock private TransactionLedgerRepository ledgerRepository;
    @Mock private WalletFeeRepository         walletFeeRepository;
    @Mock private AuditLogRepository          auditLogRepository;
    @Mock private WalletFeeConfig             walletFeeConfig;
    @Mock private CurrencyValidator           currencyValidator;
    @Mock private NotificationService         notificationService;
    @Mock private AuditService                auditService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Wallet   wallet;
    private Merchant merchant;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .customerId(1L)
                .name("Parimi Giri")
                .email("giri@example.com")
                .build();

        wallet = Wallet.builder()
                .walletId(1L)
                .customer(customer)
                .balance(new BigDecimal("1000.00"))
                .currency("INR")
                .build();

        merchant = Merchant.builder()
                .merchantId(1L)
                .merchantName("Amazon India")
                .email("merchant@amazon.in")
                .build();
    }

    // ----------------------------------------------------------------
    // Helper — builds a valid PaymentRequest (HCL: product details required)
    // ----------------------------------------------------------------
    private PaymentRequest buildRequest(BigDecimal amount, String currency) {
        PaymentRequest req = new PaymentRequest();
        req.setWalletId(1L);
        req.setMerchantId(1L);
        req.setProductName("Laptop");
        req.setProductCost(amount);
        req.setCurrency(currency);
        return req;
    }

    // ----------------------------------------------------------------
    // SUCCESS PATH
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should process payment, collect fee, credit net amount to merchant")
    void makePayment_Success_WithFeeDeduction() {
        // Arrange
        PaymentRequest request = buildRequest(new BigDecimal("500.00"), "INR");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(merchant));

        // Fee config: 2% of 500 = 10, net = 490
        when(walletFeeConfig.getFeePercentage()).thenReturn(new BigDecimal("2.00"));
        when(walletFeeConfig.calculateFee(new BigDecimal("500.00")))
                .thenReturn(new BigDecimal("10.00"));

        Transaction savedTx = Transaction.builder()
                .transactionId(101L).wallet(wallet).merchant(merchant)
                .amount(new BigDecimal("500.00"))
                .walletFee(new BigDecimal("10.00"))
                .netAmount(new BigDecimal("490.00"))
                .currency("INR").status(TransactionStatus.SUCCESS)
                .productName("Laptop").productCost(new BigDecimal("500.00"))
                .build();

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);
        when(walletFeeRepository.save(any(WalletFee.class)))
                .thenReturn(WalletFee.builder().build());
        when(ledgerRepository.save(any(TransactionLedger.class)))
                .thenReturn(TransactionLedger.builder().build());

        // Act
        TransactionResponse response = paymentService.makePayment(request);

        // Assert — full HCL fee breakdown verified
        assertThat(response.getTransactionId()).isEqualTo(101L);
        assertThat(response.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(response.getAmount()).isEqualByComparingTo("500.00");
        assertThat(response.getWalletFee()).isEqualByComparingTo("10.00");
        assertThat(response.getNetAmount()).isEqualByComparingTo("490.00");
        assertThat(response.getProductName()).isEqualTo("Laptop");

        // Wallet balance deducted
        assertThat(wallet.getBalance()).isEqualByComparingTo("500.00");

        // 3 ledger entries: DEBIT + CREDIT + FEE
        verify(ledgerRepository, times(3)).save(any(TransactionLedger.class));

        // Notifications sent (HCL Spec)
        verify(notificationService).notifyMerchant(any(Transaction.class));
        verify(notificationService).notifyCustomer(any(Transaction.class));

        // Wallet fee record saved (HCL Spec)
        verify(walletFeeRepository).save(any(WalletFee.class));
    }

    // ----------------------------------------------------------------
    // FAILURE: Insufficient Balance
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw InsufficientBalanceException and write audit — no partial saves")
    void makePayment_InsufficientBalance_NothingSaved() {
        PaymentRequest request = buildRequest(new BigDecimal("9999.00"), "INR");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(merchant));

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("insufficient balance");

        // Nothing should be saved on failure (transaction management)
        verify(transactionRepository, never()).save(any());
        verify(walletFeeRepository, never()).save(any());
        verify(ledgerRepository, never()).save(any());
        verify(notificationService, never()).notifyMerchant(any());
    }

    // ----------------------------------------------------------------
    // FAILURE: Currency mismatch
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw InvalidCurrencyException when currency mismatches wallet")
    void makePayment_CurrencyMismatch_ThrowsException() {
        PaymentRequest request = buildRequest(new BigDecimal("100.00"), "USD");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(merchant));

        // wallet is INR, payment is USD — validator throws
        doThrow(new InvalidCurrencyException(
                "Currency mismatch: Wallet is INR but payment is USD"))
                .when(currencyValidator).validateCurrencyMatch("INR", "USD");

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(InvalidCurrencyException.class)
                .hasMessageContaining("mismatch");

        verify(transactionRepository, never()).save(any());
    }

    // ----------------------------------------------------------------
    // FAILURE: Unsupported currency
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw InvalidCurrencyException for unsupported currency")
    void makePayment_UnsupportedCurrency_ThrowsException() {
        PaymentRequest request = buildRequest(new BigDecimal("100.00"), "XYZ");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(merchant));

        doThrow(new InvalidCurrencyException("Currency 'XYZ' is not supported for trading"))
                .when(currencyValidator).validateSupported("XYZ");

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(InvalidCurrencyException.class)
                .hasMessageContaining("XYZ");
    }

    // ----------------------------------------------------------------
    // FAILURE: Wallet not found
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw ResourceNotFoundException when wallet does not exist")
    void makePayment_WalletNotFound_ThrowsException() {
        PaymentRequest request = buildRequest(new BigDecimal("100.00"), "INR");
        request.setWalletId(99L);

        when(walletRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Wallet")
                .hasMessageContaining("99");
    }

    // ----------------------------------------------------------------
    // FAILURE: Merchant not found
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Should throw ResourceNotFoundException when merchant does not exist")
    void makePayment_MerchantNotFound_ThrowsException() {
        PaymentRequest request = buildRequest(new BigDecimal("100.00"), "INR");
        request.setMerchantId(99L);

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.makePayment(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Merchant")
                .hasMessageContaining("99");
    }

    // ----------------------------------------------------------------
    // Notification failure must NOT fail the payment
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Payment should succeed even if notification throws an exception")
    void makePayment_NotificationFails_PaymentStillSucceeds() {
        PaymentRequest request = buildRequest(new BigDecimal("200.00"), "INR");

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(merchantRepository.findById(1L)).thenReturn(Optional.of(merchant));
        when(walletFeeConfig.getFeePercentage()).thenReturn(new BigDecimal("2.00"));
        when(walletFeeConfig.calculateFee(any())).thenReturn(new BigDecimal("4.00"));

        Transaction savedTx = Transaction.builder()
                .transactionId(200L).wallet(wallet).merchant(merchant)
                .amount(new BigDecimal("200.00"))
                .walletFee(new BigDecimal("4.00"))
                .netAmount(new BigDecimal("196.00"))
                .currency("INR").status(TransactionStatus.SUCCESS)
                .productName("Laptop").productCost(new BigDecimal("200.00"))
                .build();

        when(transactionRepository.save(any())).thenReturn(savedTx);
        when(walletFeeRepository.save(any())).thenReturn(WalletFee.builder().build());
        when(ledgerRepository.save(any())).thenReturn(TransactionLedger.builder().build());

        // Notification throws — should be swallowed, not propagated
        doThrow(new RuntimeException("Email server down"))
                .when(notificationService).notifyMerchant(any());

        // Assert payment STILL completes
        TransactionResponse response = paymentService.makePayment(request);
        assertThat(response.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
    }
}
