package com.ewallet.payment.repository;

import com.ewallet.payment.entity.WalletFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletFeeRepository extends JpaRepository<WalletFee, Long> {

    Optional<WalletFee> findByTransaction_TransactionId(Long transactionId);
}
