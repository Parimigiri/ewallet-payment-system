package com.ewallet.payment.service;

import com.ewallet.payment.dto.request.PaymentRequest;
import com.ewallet.payment.dto.response.TransactionResponse;

import java.util.List;

public interface PaymentService {

    TransactionResponse makePayment(PaymentRequest request);

    List<TransactionResponse> getTransactionsByWallet(Long walletId);
}
