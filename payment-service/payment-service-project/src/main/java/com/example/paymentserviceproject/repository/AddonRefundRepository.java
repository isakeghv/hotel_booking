package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;
import com.example.paymentserviceproject.model.AddonRefund;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Refunded extras, by addon id.
 */
public interface AddonRefundRepository extends JpaRepository<AddonRefund, UUID> {

    /**
     * Finds the amounts of a payment's extra refunds, to work out what is left of
     * it to refund. Only {@code amount} is selected.
     *
     * @param payment the payment
     * @return the amounts of its extra refunds; empty if none
     */
    List<RefundedAmount> findAllByPayment(Payment payment);
}