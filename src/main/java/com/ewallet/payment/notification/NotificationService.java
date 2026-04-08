package com.ewallet.payment.notification;

import com.ewallet.payment.entity.Transaction;

/**
 * Contract for sending payment notifications.
 *
 * HCL Spec: "Notification must be sent to merchant on successful processing of payment."
 *
 * The interface allows the implementation to be swapped (email, SMS, webhook)
 * without changing any caller code — this is the Open/Closed Principle.
 */
public interface NotificationService {

    /**
     * Notifies the merchant that a payment has been successfully processed.
     * @param transaction the completed transaction
     */
    void notifyMerchant(Transaction transaction);

    /**
     * Notifies the customer about their payment status.
     * @param transaction the completed or failed transaction
     */
    void notifyCustomer(Transaction transaction);
}
