package com.example.paymentserviceproject.model;

/**
 * What a failed refund was for. All three match the database's check;
 * only {@link #BOOKING} is written today.
 */
public enum RefundType {
    /** A whole booking was cancelled. */
    BOOKING,
    /** One room was cancelled. */
    ITEM,
    /** One extra on a room was cancelled. */
    ADDON
}
