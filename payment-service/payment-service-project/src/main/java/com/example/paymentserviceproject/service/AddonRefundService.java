package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.AddonRefundRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * The extra-specific side of refunding a cancelled extra: the extra's refund
 * table and its refunded flag. The flow itself is in {@link PartRefundService}.
 */
@Service
public class AddonRefundService implements PartRefundKind {

    private final PartRefundService partRefundService;
    private final RefundRecordService refundRecordService;
    private final AddonRefundRepository addonRefundRepository;
    private final RefundedCache refundedCache;

    /**
     * @param partRefundService     refunds a cancelled room or extra
     * @param refundRecordService   records refunds that were made
     * @param addonRefundRepository the refunded extras
     * @param refundedCache         remembers refunds made by earlier tries
     */
    public AddonRefundService(PartRefundService partRefundService, RefundRecordService refundRecordService,
                              AddonRefundRepository addonRefundRepository, RefundedCache refundedCache){
        this.partRefundService = partRefundService;
        this.refundRecordService = refundRecordService;
        this.addonRefundRepository = addonRefundRepository;
        this.refundedCache = refundedCache;
    }

    /**
     * Refunds a cancelled extra if the 48 h rule allows it and something is left
     * of the payment. This service supplies the extra's steps to the shared flow.
     *
     * @param addonCancelledEvent the cancellation, with every field present and valid
     * @see PartRefundService#refundCancelledPart(PartCancelledEvent, PartRefundKind)
     */
    public void refundCancelledAddon(AddonCancelledEvent addonCancelledEvent){
        partRefundService.refundCancelledPart(addonCancelledEvent, this);
    }

    /**
     * @param paidPayment the extra's payment
     * @param partId      the extra's id
     * @return true if the extra was already refunded from this payment
     */
    @Override
    public boolean isRefundRecorded(Payment paidPayment, UUID partId){
        return addonRefundRepository.existsByRefundPaymentAndAddonId(paidPayment, partId);
    }

    /**
     * @param paidPayment the extra's payment
     * @param partId      the extra's id
     * @return the amount an earlier try refunded from this payment but could not record, or empty
     */
    @Override
    public Optional<Integer> earlierRefundAmount(Payment paidPayment, UUID partId){
        return refundedCache.refundedAddonAmount(paidPayment, partId);
    }

    /**
     * @param paidPayment  the payment the extra was refunded from
     * @param partId       the refunded extra's id
     * @param refundAmount the amount refunded
     */
    @Override
    public void rememberRefundAmount(Payment paidPayment, UUID partId, int refundAmount){
        refundedCache.markAddonRefunded(paidPayment, partId, refundAmount);
    }

    /**
     * Records the extra's refund.
     *
     * @param partCancelledEvent the extra's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     */
    @Override
    public void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount){
        refundRecordService.recordAddonRefund(paidPayment, partCancelledEvent.partId(), refundAmount,
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline());
    }
}
