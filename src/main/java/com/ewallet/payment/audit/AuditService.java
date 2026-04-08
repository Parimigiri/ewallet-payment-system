package com.ewallet.payment.audit;

import com.ewallet.payment.entity.AuditLog;
import com.ewallet.payment.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Writes structured audit log entries at every step of the payment lifecycle.
 *
 * HCL Spec: "Audit information must be captured throughout the transaction."
 *
 * IMPORTANT — Propagation.REQUIRES_NEW:
 * Each audit entry is saved in its OWN separate transaction.
 * This means: even if the main payment transaction fails and rolls back,
 * the audit record of that failure is still persisted.
 * Without REQUIRES_NEW, a rollback would erase the audit trail too.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    private static final String SOURCE = "PaymentService";

    /**
     * Log a successful/informational step (status = "PASS")
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logPass(Long transactionId, String event, String description) {
        save(transactionId, event, description, "PASS");
    }

    /**
     * Log a failed step (status = "FAIL")
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFail(Long transactionId, String event, String description) {
        save(transactionId, event, description, "FAIL");
    }

    /**
     * Log a compensation/rollback event
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logCompensation(Long transactionId, String description) {
        save(transactionId, "COMPENSATION_TRIGGERED", description, "FAIL");
    }

    private void save(Long transactionId, String event, String description, String status) {
        AuditLog entry = AuditLog.builder()
                .transactionId(transactionId)
                .event(event)
                .description(description)
                .status(status)
                .source(SOURCE)
                .build();
        auditLogRepository.save(entry);
        log.debug("[AUDIT] event={} | status={} | txId={} | {}", event, status, transactionId, description);
    }
}
