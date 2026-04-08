package com.ewallet.payment.service.impl;

import com.ewallet.payment.dto.request.TopUpRequest;
import com.ewallet.payment.dto.request.WalletCreateRequest;
import com.ewallet.payment.dto.response.WalletResponse;
import com.ewallet.payment.entity.Customer;
import com.ewallet.payment.entity.Wallet;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.repository.CustomerRepository;
import com.ewallet.payment.repository.WalletRepository;
import com.ewallet.payment.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public WalletResponse createWallet(WalletCreateRequest request) {
        log.info("Creating wallet for customer ID: {}", request.getCustomerId());

        // Look up the owning customer — fail fast with a clear message if missing
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        Wallet wallet = Wallet.builder()
                .customer(customer)
                .balance(request.getInitialBalance())
                .currency(request.getCurrency().toUpperCase())
                .build();

        Wallet saved = walletRepository.save(wallet);
        log.info("Wallet [{}] created for customer [{}]", saved.getWalletId(), customer.getCustomerId());

        return toResponse(saved);
    }

    @Override
    public WalletResponse getWalletById(Long walletId) {
        Wallet wallet = findWalletOrThrow(walletId);
        return toResponse(wallet);
    }

    @Override
    public List<WalletResponse> getWalletsByCustomer(Long customerId) {
        // Verify customer exists first — gives a clearer error than an empty list
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return walletRepository.findByCustomer_CustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .toList();  // Java 16+ — no need for Collectors.toList()
    }

    @Override
    public BigDecimal getBalance(Long walletId) {
        return findWalletOrThrow(walletId).getBalance();
    }

    @Override
    @Transactional
    public WalletResponse topUp(Long walletId, TopUpRequest request) {
        log.info("Topping up wallet [{}] by {}", walletId, request.getAmount());

        Wallet wallet = findWalletOrThrow(walletId);

        // add() returns a new BigDecimal — BigDecimal is immutable
        wallet.setBalance(wallet.getBalance().add(request.getAmount()));
        Wallet updated = walletRepository.save(wallet);

        log.info("Wallet [{}] new balance: {}", walletId, updated.getBalance());
        return toResponse(updated);
    }

    // ---- Shared helpers ----

    private Wallet findWalletOrThrow(Long walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletId));
    }

    private WalletResponse toResponse(Wallet wallet) {
        return WalletResponse.builder()
                .walletId(wallet.getWalletId())
                .customerId(wallet.getCustomer().getCustomerId())
                .customerName(wallet.getCustomer().getName())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}
