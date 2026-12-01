package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Refunds that moved money: what every refund has in common.
 */
public interface RefundRepository extends JpaRepository<Refund, UUID> {

    /**
     * Finds the amounts of all of a payment's refunds, to work out what is left of
     * it to refund. Only {@code amount} is selected.
     *
     * @param payment the payment
     * @return the amounts of its refunds; empty if none
     */
    List<RefundedAmount> findAllByPayment(Payment payment);
}
