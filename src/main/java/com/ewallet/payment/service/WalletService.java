package com.ewallet.payment.service;

import com.ewallet.payment.dto.request.TopUpRequest;
import com.ewallet.payment.dto.request.WalletCreateRequest;
import com.ewallet.payment.dto.response.WalletResponse;

import java.math.BigDecimal;
import java.util.List;

public interface WalletService {

    WalletResponse createWallet(WalletCreateRequest request);

    WalletResponse getWalletById(Long walletId);

    List<WalletResponse> getWalletsByCustomer(Long customerId);

    BigDecimal getBalance(Long walletId);

    WalletResponse topUp(Long walletId, TopUpRequest request);
}
