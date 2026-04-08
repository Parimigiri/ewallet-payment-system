package com.ewallet.payment.service.impl;

import com.ewallet.payment.dto.request.MerchantCreateRequest;
import com.ewallet.payment.dto.response.MerchantResponse;
import com.ewallet.payment.entity.Merchant;
import com.ewallet.payment.exception.ResourceNotFoundException;
import com.ewallet.payment.repository.MerchantRepository;
import com.ewallet.payment.service.MerchantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;

    @Override
    @Transactional
    public MerchantResponse registerMerchant(MerchantCreateRequest request) {
        log.info("Registering merchant: {}", request.getMerchantName());

        Merchant merchant = Merchant.builder()
                .merchantName(request.getMerchantName())
                .email(request.getEmail())
                .build();

        Merchant saved = merchantRepository.save(merchant);
        log.info("Merchant registered with ID: {}", saved.getMerchantId());

        return toResponse(saved);
    }

    @Override
    public MerchantResponse getMerchantById(Long merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));
        return toResponse(merchant);
    }

    private MerchantResponse toResponse(Merchant merchant) {
        return MerchantResponse.builder()
                .merchantId(merchant.getMerchantId())
                .merchantName(merchant.getMerchantName())
                .email(merchant.getEmail())
                .createdAt(merchant.getCreatedAt())
                .build();
    }
}
