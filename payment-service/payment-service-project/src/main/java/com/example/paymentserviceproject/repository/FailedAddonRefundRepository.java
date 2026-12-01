package com.example.paymentserviceproject.repository;

import com.example.paymentserviceproject.model.FailedAddonRefund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Failed refunds of extras. Only the inherited {@code save} is used.
 */
public interface FailedAddonRefundRepository extends JpaRepository<FailedAddonRefund, UUID> {
}
