package com.ewallet.payment.controller;

import com.ewallet.payment.dto.request.PaymentRequest;
import com.ewallet.payment.dto.response.ApiResponse;
import com.ewallet.payment.dto.response.TransactionResponse;
import com.ewallet.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "Make payments and view transaction history")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Make a payment from a wallet to a merchant")
    public ResponseEntity<ApiResponse<TransactionResponse>> makePayment(
            @Valid @RequestBody PaymentRequest request) {

        // @RequestBody + DTO (not @RequestParam) is the REST-standard way
        // to send structured data in a POST request body
        TransactionResponse transaction = paymentService.makePayment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed successfully", transaction));
    }

    @GetMapping("/wallet/{walletId}")
    @Operation(summary = "Get transaction history for a wallet")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionHistory(
            @PathVariable Long walletId) {

        List<TransactionResponse> transactions = paymentService.getTransactionsByWallet(walletId);
        return ResponseEntity.ok(ApiResponse.success("Transactions fetched", transactions));
    }
}
