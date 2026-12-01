package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.ItemRefund;
import com.example.paymentserviceproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Refunds of rooms.
 */
public interface ItemRefundRepository extends JpaRepository<ItemRefund, UUID> {

    /**
     * @param payment the payment
     * @param itemId  the room
     * @return true if the room was already refunded for this payment
     */
    boolean existsByRefundPaymentAndItemId(Payment payment, UUID itemId);
}
