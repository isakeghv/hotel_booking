package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.model.AddonRefund;
import com.example.paymentserviceproject.model.BookingRefund;
import com.example.paymentserviceproject.model.ItemRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.model.Refund;
import com.example.paymentserviceproject.repository.AddonRefundRepository;
import com.example.paymentserviceproject.repository.BookingRefundRepository;
import com.example.paymentserviceproject.repository.ItemRefundRepository;
import com.example.paymentserviceproject.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Records refunds that were made: one row in {@code refunds} and one in the
 * table of the refund's kind, saved together in one transaction, so a refund is
 * never recorded without its kind.
 */
@Service
public class RefundRecordService {

    private final RefundRepository refundRepository;
    private final BookingRefundRepository bookingRefundRepository;
    private final ItemRefundRepository itemRefundRepository;
    private final AddonRefundRepository addonRefundRepository;
    private final Clock clock;

    /**
     * @param refundRepository        every refund of a payment
     * @param bookingRefundRepository the refunded bookings
     * @param itemRefundRepository    the refunded rooms
     * @param addonRefundRepository   the refunded extras
     * @param clock                   the clock every "now" is read from
     */
    public RefundRecordService(RefundRepository refundRepository, BookingRefundRepository bookingRefundRepository,
                               ItemRefundRepository itemRefundRepository,
                               AddonRefundRepository addonRefundRepository, Clock clock){
        this.refundRepository = refundRepository;
        this.bookingRefundRepository = bookingRefundRepository;
        this.itemRefundRepository = itemRefundRepository;
        this.addonRefundRepository = addonRefundRepository;
        this.clock = clock;
    }

    /**
     * Records a whole booking's refund.
     *
     * @param paidPayment          the payment refunded; its booking is the refunded one
     * @param refundAmount         what was refunded
     * @param cancelledAt          when the booking was given up
     * @param ignoreRefundDeadline whether the 48 h rule was skipped
     */
    @Transactional
    public void recordBookingRefund(Payment paidPayment, int refundAmount, Instant cancelledAt,
                                    boolean ignoreRefundDeadline){
        UUID bookingId = paidPayment.getBookingId();
        Refund savedRefund = saveRefund(paidPayment, refundAmount, cancelledAt, ignoreRefundDeadline);
        BookingRefund bookingRefund = new BookingRefund(savedRefund, bookingId);
        bookingRefundRepository.save(bookingRefund);
    }

    /**
     * Records a room's refund.
     *
     * @param paidPayment          the payment refunded
     * @param itemId               the refunded room
     * @param refundAmount         what was refunded
     * @param cancelledAt          when the room was cancelled
     * @param ignoreRefundDeadline whether the 48 h rule was skipped
     */
    @Transactional
    public void recordItemRefund(Payment paidPayment, UUID itemId, int refundAmount, Instant cancelledAt,
                                 boolean ignoreRefundDeadline){
        Refund savedRefund = saveRefund(paidPayment, refundAmount, cancelledAt, ignoreRefundDeadline);
        ItemRefund itemRefund = new ItemRefund(savedRefund, itemId);
        itemRefundRepository.save(itemRefund);
    }

    /**
     * Records an extra's refund.
     *
     * @param paidPayment          the payment refunded
     * @param addonId              the refunded extra
     * @param refundAmount         what was refunded
     * @param cancelledAt          when the extra was cancelled
     * @param ignoreRefundDeadline whether the 48 h rule was skipped
     */
    @Transactional
    public void recordAddonRefund(Payment paidPayment, UUID addonId, int refundAmount, Instant cancelledAt,
                                  boolean ignoreRefundDeadline){
        Refund savedRefund = saveRefund(paidPayment, refundAmount, cancelledAt, ignoreRefundDeadline);
        AddonRefund addonRefund = new AddonRefund(savedRefund, addonId);
        addonRefundRepository.save(addonRefund);
    }

    /**
     * Saves the refund's row in {@code refunds}, recorded now. Joins the caller's
     * transaction.
     *
     * @param paidPayment          the payment refunded
     * @param refundAmount         what was refunded
     * @param cancelledAt          when the refunded booking, room or extra was cancelled
     * @param ignoreRefundDeadline whether the 48 h rule was skipped
     * @return the saved refund, for its kind's row
     */
    private Refund saveRefund(Payment paidPayment, int refundAmount, Instant cancelledAt,
                              boolean ignoreRefundDeadline){
        Instant recordedAt = Instant.now(clock);
        Refund refund = new Refund(paidPayment, refundAmount, cancelledAt, ignoreRefundDeadline, recordedAt);
        return refundRepository.save(refund);
    }
}
