package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.dto.refund.RefundedAmount;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.RefundRepository;
import com.example.paymentserviceproject.utils.RefundAmounts;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Works out how much of a payment can still be refunded, so the refunds of one
 * payment together never add up to more than was paid.
 */
@Service
public class RefundableAmountService {

    private final RefundRepository refundRepository;

    /**
     * @param refundRepository every refund of a payment
     */
    public RefundableAmountService(RefundRepository refundRepository){
        this.refundRepository = refundRepository;
    }

    /**
     * What is left of a payment after every refund recorded for it: of the
     * booking, its rooms and its extras. Call it while holding the booking's
     * lock, so the refunds cannot change meanwhile.
     * <p>
     * Known limit: a refund that was made but not recorded yet (flagged in Redis,
     * its record failed) is not counted. Another refund of the same payment in
     * that window can pay its share again (see edgecase-notes.md, 12).
     *
     * @param paidPayment the booking's payment
     * @return what can still be refunded; 0 or less if nothing is left
     */
    public int refundableAmountOf(Payment paidPayment){
        List<RefundedAmount> refundedAmounts = refundRepository.findAllByPayment(paidPayment);
        int refundedTotal = RefundAmounts.totalOf(refundedAmounts);
        return paidPayment.getAmount() - refundedTotal;
    }
}
