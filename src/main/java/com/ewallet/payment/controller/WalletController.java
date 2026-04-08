package com.ewallet.payment.controller;

import com.ewallet.payment.dto.request.TopUpRequest;
import com.ewallet.payment.dto.request.WalletCreateRequest;
import com.ewallet.payment.dto.response.ApiResponse;
import com.ewallet.payment.dto.response.WalletResponse;
import com.ewallet.payment.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "Create wallets, check balance, top-up funds")
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    @Operation(summary = "Create a new wallet for a customer")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(
            @Valid @RequestBody WalletCreateRequest request) {

        WalletResponse wallet = walletService.createWallet(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Wallet created successfully", wallet));
    }

    @GetMapping("/{walletId}")
    @Operation(summary = "Get wallet details by ID")
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(
            @PathVariable Long walletId) {

        return ResponseEntity.ok(
                ApiResponse.success("Wallet fetched", walletService.getWalletById(walletId)));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all wallets belonging to a customer")
    public ResponseEntity<ApiResponse<List<WalletResponse>>> getWalletsByCustomer(
            @PathVariable Long customerId) {

        List<WalletResponse> wallets = walletService.getWalletsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success("Wallets fetched", wallets));
    }

    @GetMapping("/{walletId}/balance")
    @Operation(summary = "Get current balance of a wallet")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(
            @PathVariable Long walletId) {

        BigDecimal balance = walletService.getBalance(walletId);
        return ResponseEntity.ok(ApiResponse.success("Balance fetched", balance));
    }

    @PatchMapping("/{walletId}/top-up")
    @Operation(summary = "Add funds to a wallet")
    public ResponseEntity<ApiResponse<WalletResponse>> topUp(
            @PathVariable Long walletId,
            @Valid @RequestBody TopUpRequest request) {

        WalletResponse wallet = walletService.topUp(walletId, request);
        return ResponseEntity.ok(ApiResponse.success("Wallet topped up successfully", wallet));
    }
}
