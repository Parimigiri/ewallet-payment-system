package com.ewallet.payment.service;

import com.ewallet.payment.dto.request.MerchantCreateRequest;
import com.ewallet.payment.dto.response.MerchantResponse;

public interface MerchantService {

    MerchantResponse registerMerchant(MerchantCreateRequest request);

    MerchantResponse getMerchantById(Long merchantId);
}
