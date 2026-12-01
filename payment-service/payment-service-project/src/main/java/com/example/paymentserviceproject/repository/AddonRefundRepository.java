package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.AddonRefund;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Refunds of extras.
 */
public interface AddonRefundRepository extends JpaRepository<AddonRefund, UUID> {

    /**
     * @param payment the payment
     * @param addonId the extra
     * @return true if the extra was already refunded for this payment
     */
    boolean existsByRefundPaymentAndAddonId(Payment payment, UUID addonId);
}
