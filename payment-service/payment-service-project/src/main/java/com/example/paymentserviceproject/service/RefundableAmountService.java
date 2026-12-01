package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.AddonRefundRepository;
import com.example.paymentserviceproject.repository.ItemRefundRepository;
import com.example.paymentserviceproject.utils.RefundAmounts;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Works out how much of a payment can still be refunded, so the refunds of one
 * booking together never add up to more than was paid.
 */
@Service
public class RefundableAmountService {

    private final ItemRefundRepository itemRefundRepository;
    private final AddonRefundRepository addonRefundRepository;

    /**
     * @param itemRefundRepository  the refunded rooms
     * @param addonRefundRepository the refunded extras
     */
    public RefundableAmountService(ItemRefundRepository itemRefundRepository,
                                   AddonRefundRepository addonRefundRepository){
        this.itemRefundRepository = itemRefundRepository;
        this.addonRefundRepository = addonRefundRepository;
    }

    /**
     * What is left of a payment after the rooms and extras refunded on their own.
     * Booking refunds are not counted: a booking refund ends the booking, and a
     * repeat is stopped by {@code booking_refunds}' primary key. Call it while
     * holding the booking's lock, so the refunds cannot change meanwhile.
     * <p>
     * Room and extra refunds must be written under the same booking lock, and
     * refused once the booking is refunded (or flagged as refunded): booking
     * refunds are not counted here, and a booking refund's retry relies on this
     * amount not changing between its tries.
     * <p>
     * Known limit: a room or extra whose refund was made but not recorded yet
     * (flagged in Redis, its record failed) is not counted. A booking refund, or
     * another room's or extra's refund, in that window can pay its share again
     * (see edgecase-notes.md, 12).
     *
     * @param paidPayment the booking's successful payment
     * @return what can still be refunded; 0 or less if nothing is left
     */
    public int refundableAmountOf(Payment paidPayment){
        List<RefundedAmount> refundedRoomAmounts = itemRefundRepository.findAllByPayment(paidPayment);
        int refundedForRooms = RefundAmounts.totalOf(refundedRoomAmounts);

        List<RefundedAmount> refundedExtraAmounts = addonRefundRepository.findAllByPayment(paidPayment);
        int refundedForExtras = RefundAmounts.totalOf(refundedExtraAmounts);

        return paidPayment.getAmount() - refundedForRooms - refundedForExtras;
    }
}
