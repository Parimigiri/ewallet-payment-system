package com.ewallet.payment.service.impl;

import com.ewallet.payment.audit.AuditService;
import com.ewallet.payment.config.CurrencyValidator;
import com.ewallet.payment.config.WalletFeeConfig;
import com.ewallet.payment.dto.request.PaymentRequest;
import com.ewallet.payment.dto.response.TransactionResponse;
import com.ewallet.payment.entity.*;
import com.ewallet.payment.exception.InsufficientBalanceException;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.notification.NotificationService;
import com.ewallet.payment.repository.*;
import com.ewallet.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Core payment processing service — implements the full HCL Business Workflow:
 *
 *  1. INITIATION  → Load wallet & merchant, validate currency, check balance
 *  2. PAYMENT     → Deduct from wallet, create Transaction record
 *  3. FEE         → Calculate and record wallet fee; determine net merchant amount
 *  4. LEDGER      → Write double-entry bookkeeping (DEBIT + CREDIT + FEE lines)
 *  5. NOTIFY      → Notify merchant and customer
 *  6. AUDIT       → Write audit entry at EVERY step above
 *
 * Transaction Management:
 *   The entire payment flow runs inside ONE @Transactional boundary.
 *   If ANY step throws an exception, ALL DB changes roll back automatically.
 *   The AuditService uses Propagation.REQUIRES_NEW so audit entries survive rollbacks.
 *
 * HCL Spec compliance:
 *   ✅ Wallet balance validation
 *   ✅ Currency validation (supported + wallet/payment match)
 *   ✅ Wallet fee collection (configurable %)
 *   ✅ Merchant credited with net amount (amount - fee)
 *   ✅ Double-entry transaction ledger updated
 *   ✅ Merchant notification sent
 *   ✅ Customer notification sent
 *   ✅ Audit captured at every step
 *   ✅ Transaction compensation on failure (rollback + audit log)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final WalletRepository             walletRepository;
    private final MerchantRepository           merchantRepository;
    private final TransactionRepository        transactionRepository;
    private final TransactionLedgerRepository  ledgerRepository;
    private final WalletFeeRepository          walletFeeRepository;
    private final AuditLogRepository           auditLogRepository;
    private final WalletFeeConfig              walletFeeConfig;
    private final CurrencyValidator            currencyValidator;
    private final NotificationService          notificationService;
    private final AuditService                 auditService;

    @Override
    @Transactional  // write operation — entire method is one atomic DB transaction
    public TransactionResponse makePayment(PaymentRequest request) {
        log.info("Payment initiated — wallet={}, merchant={}, product='{}', amount={} {}",
                request.getWalletId(), request.getMerchantId(),
                request.getProductName(), request.getProductCost(), request.getCurrency());

        // ================================================================
        // STAGE 1: INITIATION — Load entities, validate currency & balance
        // HCL Spec: "Wallet should show customer details, account details
        //            and wallet balance in the first step"
        // ================================================================
        auditService.logPass(null, "PAYMENT_INITIATED",
                "Payment initiated for product: " + request.getProductName()
                + ", amount: " + request.getProductCost() + " " + request.getCurrency());

        Wallet wallet = walletRepository.findById(request.getWalletId())
                .orElseThrow(() -> {
                    auditService.logFail(null, "WALLET_LOAD_FAILED",
                            "Wallet not found: " + request.getWalletId());
                    return new ResourceNotFoundException("Wallet", request.getWalletId());
                });

        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> {
                    auditService.logFail(null, "MERCHANT_LOAD_FAILED",
                            "Merchant not found: " + request.getMerchantId());
                    return new ResourceNotFoundException("Merchant", request.getMerchantId());
                });

        auditService.logPass(null, "ENTITIES_LOADED",
                "Wallet [" + wallet.getWalletId() + "] and Merchant ["
                + merchant.getMerchantName() + "] loaded successfully");

        // ----------------------------------------------------------------
        // Currency validation — HCL Spec: "Check if it is valid currency to trade"
        // ----------------------------------------------------------------
        currencyValidator.validateSupported(request.getCurrency());
        currencyValidator.validateCurrencyMatch(wallet.getCurrency(), request.getCurrency());

        auditService.logPass(null, "CURRENCY_VALIDATED",
                "Currency " + request.getCurrency() + " validated successfully");

        // ----------------------------------------------------------------
        // Balance check — HCL Spec: "Validate if wallet balance is sufficient"
        // ----------------------------------------------------------------
        BigDecimal paymentAmount = request.getProductCost();

        if (wallet.getBalance().compareTo(paymentAmount) < 0) {
            auditService.logFail(null, "BALANCE_CHECK_FAILED",
                    "Insufficient balance. Available: " + wallet.getBalance()
                    + ", Required: " + paymentAmount);
            throw new InsufficientBalanceException(
                    wallet.getWalletId(),
                    wallet.getBalance().doubleValue(),
                    paymentAmount.doubleValue());
        }

        auditService.logPass(null, "BALANCE_CHECK_PASSED",
                "Balance sufficient. Available: " + wallet.getBalance()
                + ", Required: " + paymentAmount);

        // ================================================================
        // STAGE 2: PAYMENT — Deduct from wallet, create Transaction
        // HCL Spec: "Deduct the transaction amount from wallet"
        // ================================================================
        wallet.setBalance(wallet.getBalance().subtract(paymentAmount));
        walletRepository.save(wallet);

        // Create the transaction record with PENDING status initially
        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .merchant(merchant)
                .amount(paymentAmount)
                .currency(request.getCurrency())
                .status(TransactionStatus.PENDING)
                .productName(request.getProductName())
                .productCost(request.getProductCost())
                .build();
        Transaction savedTx = transactionRepository.save(transaction);

        auditService.logPass(savedTx.getTransactionId(), "AMOUNT_DEDUCTED",
                "Deducted " + paymentAmount + " " + request.getCurrency()
                + " from wallet [" + wallet.getWalletId() + "]. New balance: "
                + wallet.getBalance());

        // ================================================================
        // STAGE 3: FEE — Calculate wallet fee, determine net merchant amount
        // HCL Spec: "Wallet fee must be collected after successful processing;
        //            merchant credited with money AFTER deducting the wallet fee"
        // ================================================================
        BigDecimal feeAmount    = walletFeeConfig.calculateFee(paymentAmount);
        BigDecimal netAmount    = paymentAmount.subtract(feeAmount);

        // Update transaction with fee details
        savedTx.setWalletFee(feeAmount);
        savedTx.setNetAmount(netAmount);
        transactionRepository.save(savedTx);

        // Persist the fee record
        WalletFee walletFeeRecord = WalletFee.builder()
                .transaction(savedTx)
                .feePercentage(walletFeeConfig.getFeePercentage())
                .feeAmount(feeAmount)
                .netMerchantAmount(netAmount)
                .currency(request.getCurrency())
                .build();
        walletFeeRepository.save(walletFeeRecord);

        auditService.logPass(savedTx.getTransactionId(), "FEE_COLLECTED",
                "Wallet fee collected: " + feeAmount + " " + request.getCurrency()
                + " (" + walletFeeConfig.getFeePercentage() + "%). "
                + "Net to merchant: " + netAmount);

        // ================================================================
        // STAGE 4: LEDGER — Double-entry bookkeeping
        // HCL Spec: "Update transaction ledger"
        // Three entries: DEBIT (wallet) + CREDIT (merchant) + FEE
        // ================================================================
        saveDebitEntry(savedTx, paymentAmount, merchant.getMerchantName());
        saveCreditEntry(savedTx, netAmount, wallet.getWalletId());
        saveFeeEntry(savedTx, feeAmount);

        auditService.logPass(savedTx.getTransactionId(), "LEDGER_UPDATED",
                "Transaction ledger updated with 3 entries: DEBIT + CREDIT + FEE");

        // ================================================================
        // STAGE 5: Mark transaction SUCCESS
        // ================================================================
        savedTx.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(savedTx);

        auditService.logPass(savedTx.getTransactionId(), "PAYMENT_COMPLETED",
                "Transaction [" + savedTx.getTransactionId() + "] completed successfully");

        // ================================================================
        // STAGE 6: NOTIFICATIONS
        // HCL Spec: "Notification must be sent to merchant on successful payment"
        //           "User must be notified status accurately"
        // ================================================================
        try {
            notificationService.notifyMerchant(savedTx);
            auditService.logPass(savedTx.getTransactionId(), "MERCHANT_NOTIFIED",
                    "Merchant [" + merchant.getMerchantName() + "] notified successfully");

            notificationService.notifyCustomer(savedTx);
            auditService.logPass(savedTx.getTransactionId(), "CUSTOMER_NOTIFIED",
                    "Customer [wallet: " + wallet.getWalletId() + "] notified successfully");
        } catch (Exception e) {
            // Notification failure must NOT fail the payment — just log the issue
            log.warn("Notification failed for transaction [{}]: {}", savedTx.getTransactionId(), e.getMessage());
            auditService.logFail(savedTx.getTransactionId(), "NOTIFICATION_FAILED",
                    "Notification error (payment still succeeded): " + e.getMessage());
        }

        log.info("Payment SUCCESS — txId={}, amount={}, fee={}, net={}",
                savedTx.getTransactionId(), paymentAmount, feeAmount, netAmount);

        return toResponse(savedTx);
    }

    @Override
    public List<TransactionResponse> getTransactionsByWallet(Long walletId) {
        if (!walletRepository.existsById(walletId)) {
            throw new ResourceNotFoundException("Wallet", walletId);
        }
        return transactionRepository.findByWallet_WalletIdOrderByCreatedAtDesc(walletId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ================================================================
    // Private helpers — ledger entry builders
    // ================================================================

    private void saveDebitEntry(Transaction tx, BigDecimal amount, String merchantName) {
        ledgerRepository.save(TransactionLedger.builder()
                .transaction(tx)
                .debitAmount(amount)
                .creditAmount(null)
                .description("WALLET_DEBIT - Payment to " + merchantName)
                .build());
    }

    private void saveCreditEntry(Transaction tx, BigDecimal netAmount, Long walletId) {
        ledgerRepository.save(TransactionLedger.builder()
                .transaction(tx)
                .debitAmount(null)
                .creditAmount(netAmount)
                .description("MERCHANT_CREDIT - Net credit from wallet " + walletId)
                .build());
    }

    private void saveFeeEntry(Transaction tx, BigDecimal feeAmount) {
        ledgerRepository.save(TransactionLedger.builder()
                .transaction(tx)
                .debitAmount(feeAmount)
                .creditAmount(null)
                .description("WALLET_FEE - Platform service fee collected")
                .build());
    }

    private TransactionResponse toResponse(Transaction tx) {
        return TransactionResponse.builder()
                .transactionId(tx.getTransactionId())
                .walletId(tx.getWallet().getWalletId())
                .merchantId(tx.getMerchant().getMerchantId())
                .merchantName(tx.getMerchant().getMerchantName())
                .productName(tx.getProductName())
                .productCost(tx.getProductCost())
                .amount(tx.getAmount())
                .walletFee(tx.getWalletFee())
                .netAmount(tx.getNetAmount())
                .currency(tx.getCurrency())
                .status(tx.getStatus())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
