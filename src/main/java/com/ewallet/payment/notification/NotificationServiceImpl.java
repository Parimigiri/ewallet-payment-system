package com.ewallet.payment.notification;

import com.ewallet.payment.entity.Transaction;
import com.ewallet.payment.entity.TransactionStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Notification implementation using structured logging.
 *
 * In a real production system, this class would:
 *   - Send an email via JavaMailSender / SendGrid
 *   - Send an SMS via Twilio
 *   - POST to a merchant webhook URL
 *   - Publish an event to Kafka/RabbitMQ
 *
 * For the HCL hackathon scope, we log the notification as a simulation.
 * The interface contract is fulfilled; swapping the implementation is trivial.
 */
@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void notifyMerchant(Transaction transaction) {
        // In production: call email/SMS/webhook service here
        log.info(
            "[NOTIFICATION → MERCHANT] " +
            "Merchant: '{}' (ID: {}) | " +
            "Transaction: {} | " +
            "Product: '{}' | " +
            "Amount: {} {} | " +
            "Net credited (after fee): {} {} | " +
            "Status: {}",
            transaction.getMerchant().getMerchantName(),
            transaction.getMerchant().getMerchantId(),
            transaction.getTransactionId(),
            transaction.getProductName(),
            transaction.getAmount(), transaction.getCurrency(),
            transaction.getNetAmount(), transaction.getCurrency(),
            transaction.getStatus()
        );
    }

    @Override
    public void notifyCustomer(Transaction transaction) {
        String statusMessage = transaction.getStatus() == TransactionStatus.SUCCESS
                ? "Your payment of " + transaction.getAmount() + " " + transaction.getCurrency()
                  + " to " + transaction.getMerchant().getMerchantName() + " was successful."
                : "Your payment of " + transaction.getAmount() + " " + transaction.getCurrency()
                  + " to " + transaction.getMerchant().getMerchantName() + " FAILED.";

        // In production: send to customer's email/push notification
        log.info(
            "[NOTIFICATION → CUSTOMER] " +
            "Wallet ID: {} | Transaction ID: {} | {}",
            transaction.getWallet().getWalletId(),
            transaction.getTransactionId(),
            statusMessage
        );
    }
}
