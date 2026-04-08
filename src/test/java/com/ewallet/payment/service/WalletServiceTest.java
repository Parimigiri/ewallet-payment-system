package com.ewallet.payment.service;

import com.ewallet.payment.dto.request.TopUpRequest;
import com.ewallet.payment.dto.request.WalletCreateRequest;
import com.ewallet.payment.dto.response.WalletResponse;
import com.ewallet.payment.entity.Customer;
import com.ewallet.payment.entity.Wallet;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.repository.CustomerRepository;
import com.ewallet.payment.repository.WalletRepository;
import com.ewallet.payment.service.impl.WalletServiceImpl;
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

@ExtendWith(MockitoExtension.class)
@DisplayName("WalletService Unit Tests")
class WalletServiceTest {

    @Mock private WalletRepository walletRepository;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    private Customer customer;
    private Wallet wallet;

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
                .balance(new BigDecimal("500.00"))
                .currency("INR")
                .build();
    }

    @Test
    @DisplayName("Should create a wallet and return WalletResponse")
    void createWallet_Success() {
        WalletCreateRequest request = new WalletCreateRequest();
        request.setCustomerId(1L);
        request.setInitialBalance(new BigDecimal("500.00"));
        request.setCurrency("INR");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(walletRepository.save(any(Wallet.class))).thenReturn(wallet);

        WalletResponse response = walletService.createWallet(request);

        assertThat(response.getWalletId()).isEqualTo(1L);
        assertThat(response.getBalance()).isEqualByComparingTo("500.00");
        assertThat(response.getCurrency()).isEqualTo("INR");
        assertThat(response.getCustomerName()).isEqualTo("Parimi Giri");

        verify(walletRepository).save(any(Wallet.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for unknown customer on wallet create")
    void createWallet_CustomerNotFound() {
        WalletCreateRequest request = new WalletCreateRequest();
        request.setCustomerId(99L);
        request.setInitialBalance(BigDecimal.TEN);
        request.setCurrency("USD");

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.createWallet(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should increase wallet balance on top-up")
    void topUp_Success() {
        TopUpRequest request = new TopUpRequest();
        request.setAmount(new BigDecimal("200.00"));

        Wallet updatedWallet = Wallet.builder()
                .walletId(1L)
                .customer(customer)
                .balance(new BigDecimal("700.00"))   // 500 + 200
                .currency("INR")
                .build();

        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(updatedWallet);

        WalletResponse response = walletService.topUp(1L, request);

        assertThat(response.getBalance()).isEqualByComparingTo("700.00");
    }

    @Test
    @DisplayName("Should return correct balance for a wallet")
    void getBalance_Success() {
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));

        BigDecimal balance = walletService.getBalance(1L);

        assertThat(balance).isEqualByComparingTo("500.00");
    }
}
