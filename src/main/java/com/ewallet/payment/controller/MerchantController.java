package com.ewallet.payment.controller;

import com.ewallet.payment.dto.request.MerchantCreateRequest;
import com.ewallet.payment.dto.response.ApiResponse;
import com.ewallet.payment.dto.response.MerchantResponse;
import com.ewallet.payment.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchants")
@RequiredArgsConstructor
@Tag(name = "Merchant", description = "Register and look up merchants")
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping
    @Operation(summary = "Register a new merchant")
    public ResponseEntity<ApiResponse<MerchantResponse>> registerMerchant(
            @Valid @RequestBody MerchantCreateRequest request) {

        MerchantResponse merchant = merchantService.registerMerchant(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Merchant registered successfully", merchant));
    }

    @GetMapping("/{merchantId}")
    @Operation(summary = "Get merchant by ID")
    public ResponseEntity<ApiResponse<MerchantResponse>> getMerchant(
            @PathVariable Long merchantId) {

        MerchantResponse merchant = merchantService.getMerchantById(merchantId);
        return ResponseEntity.ok(ApiResponse.success("Merchant fetched", merchant));
    }
}
