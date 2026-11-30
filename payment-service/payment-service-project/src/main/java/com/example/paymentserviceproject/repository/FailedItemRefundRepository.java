package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.FailedItemRefund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Failed refunds of rooms. Only the inherited {@code save} is used.
 */
public interface FailedItemRefundRepository extends JpaRepository<FailedItemRefund, UUID> {
}
