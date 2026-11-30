package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;
import com.example.paymentserviceproject.model.ItemRefund;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Refunded rooms, by item id.
 */
public interface ItemRefundRepository extends JpaRepository<ItemRefund, UUID> {

    /**
     * Finds the amounts of a payment's room refunds, to work out what is left of
     * it to refund. Only {@code amount} is selected.
     *
     * @param payment the payment
     * @return the amounts of its room refunds; empty if none
     */
    List<RefundedAmount> findAllByPayment(Payment payment);
}
