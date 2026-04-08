package com.ewallet.payment.repository;

import com.ewallet.payment.entity.TransactionLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionLedgerRepository extends JpaRepository<TransactionLedger, Long> {

    // Fetch both ledger lines (debit + credit) for a given transaction
    List<TransactionLedger> findByTransaction_TransactionId(Long transactionId);
}
