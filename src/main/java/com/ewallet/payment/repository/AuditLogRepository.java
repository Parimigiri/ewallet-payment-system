package com.ewallet.payment.repository;

import com.ewallet.payment.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Fetch full audit trail for a given transaction, in chronological order
    List<AuditLog> findByTransactionIdOrderByCreatedAtAsc(Long transactionId);
}
