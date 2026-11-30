package com.example.paymentserviceproject.utils;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;

import java.util.List;

/**
 * Adds up refunded amounts.
 */
public final class RefundAmounts {

    private RefundAmounts(){}

    /**
     * @param refundedAmounts the refunds to add up
     * @return their total, or 0 if there are none
     */
    public static int totalOf(List<RefundedAmount> refundedAmounts){
        return refundedAmounts.stream()
                .mapToInt(RefundedAmount::amount)
                .sum();
    }
}
