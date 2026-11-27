package com.example.paymentserviceproject.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One charge attempt. Every attempt gets its own row, so there is a full
 * history. It is saved as {@link PaymentStatus#PENDING} before the charge,
 * then marked as succeeded or failed. Card data is never stored: only the
 * card's last 4 digits.
 */
@Entity
@Table(name = "payments")
public class Payment extends AssignedIdEntity {

    // Created when the payment is constructed, so it is known before the row is saved
    @Id
    private UUID paymentId;

    // The booking-service's bookingId this attempt is for. Only stored: there is no foreign key across services
    @Column(nullable = false)
    private UUID bookingId;

    @Column(nullable = false)
    private UUID userId;

    // Whole units of the currency
    @Column(nullable = false)
    private int amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    // Never the full card number or the security code
    @Column(name = "card_last4", nullable = false, length = 4)
    private String cardLastFourDigits;

    @Column(nullable = false)
    private Instant createdAt;

    /**
     * Required by JPA.
     */
    protected Payment(){}

    /**
     * Creates a pending charge attempt with a new id.
     *
     * @param bookingId          the booking to charge
     * @param userId             who pays
     * @param amount             the amount to charge, in whole units of the currency
     * @param currency           the currency of the amount
     * @param cardLastFourDigits the last 4 digits of the card
     * @param createdAt          when the attempt started
     */
    public Payment(UUID bookingId, UUID userId, int amount, String currency,
                   String cardLastFourDigits, Instant createdAt){
        this.paymentId = UUID.randomUUID();
        this.bookingId = bookingId;
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.status = PaymentStatus.PENDING;
        this.cardLastFourDigits = cardLastFourDigits;
        this.createdAt = createdAt;
    }

    /**
     * @return the id Spring Data uses; the same as {@link #getPaymentId()}
     */
    @Override
    public UUID getId(){
        return paymentId;
    }

    /**
     * @return the payment's id
     */
    public UUID getPaymentId(){
        return paymentId;
    }

    /**
     * @return the charged amount, in whole units of the currency
     */
    public int getAmount(){
        return amount;
    }

    /**
     * @return the currency of the amount
     */
    public String getCurrency(){
        return currency;
    }

    /**
     * Tells whether this payment charged exactly the given amount and currency.
     *
     * @param amount   the amount to compare with
     * @param currency the currency to compare with
     * @return true if both are the same as this payment's
     */
    public boolean hasAmountAndCurrency(int amount, String currency){
        return this.amount == amount && this.currency.equals(currency);
    }

    /**
     * Records that the charge succeeded. Only called on the pending attempt that
     * was just saved. The database refuses a second successful payment for the
     * same booking.
     */
    public void markSucceeded(){
        this.status = PaymentStatus.SUCCESS;
    }

    /**
     * Records that the charge was declined. Only called on the pending attempt
     * that was just saved.
     */
    public void markFailed(){
        this.status = PaymentStatus.FAILED;
    }
}
