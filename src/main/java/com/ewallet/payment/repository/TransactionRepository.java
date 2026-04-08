package com.ewallet.payment.repository;

import com.ewallet.payment.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Get full payment history for a wallet (newest first)
    List<Transaction> findByWallet_WalletIdOrderByCreatedAtDesc(Long walletId);

    // Get all payments received by a merchant
    List<Transaction> findByMerchant_MerchantIdOrderByCreatedAtDesc(Long merchantId);
}
