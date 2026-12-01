package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.AddonCancelledEvent;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.AddonRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.AddonRefundRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * The extra-specific side of refunding a cancelled extra: the extra's refund
 * table and its refunded flag. The flow itself is in {@link PartRefundService}.
 */
@Service
public class AddonRefundService implements PartRefundKind {

    private final PartRefundService partRefundService;
    private final AddonRefundRepository addonRefundRepository;
    private final RefundedCache refundedCache;

    /**
     * @param partRefundService     refunds a cancelled room or extra
     * @param addonRefundRepository the refunded extras
     * @param refundedCache         remembers refunds made by earlier tries
     */
    public AddonRefundService(PartRefundService partRefundService, AddonRefundRepository addonRefundRepository,
                              RefundedCache refundedCache){
        this.partRefundService = partRefundService;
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
     * @param partId the extra's id
     * @return true if the extra already has its own refund record
     */
    @Override
    public boolean isRefundRecorded(UUID partId){
        return addonRefundRepository.existsById(partId);
    }

    /**
     * @param partId the extra's id
     * @return the amount an earlier try refunded but could not record, or empty
     */
    @Override
    public Optional<Integer> earlierRefundAmount(UUID partId){
        return refundedCache.refundedAddonAmount(partId);
    }

    /**
     * @param partId       the refunded extra's id
     * @param refundAmount the amount refunded
     */
    @Override
    public void rememberRefundAmount(UUID partId, int refundAmount){
        refundedCache.markAddonRefunded(partId, refundAmount);
    }

    /**
     * Saves the extra's refund record at once, so a refused row throws here.
     *
     * @param partCancelledEvent the extra's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     * @param recordedAt         when the refund was recorded
     */
    @Override
    public void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount,
                                 Instant recordedAt){
        AddonRefund addonRefund = new AddonRefund(partCancelledEvent.partId(), paidPayment, refundAmount,
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline(), recordedAt);
        addonRefundRepository.saveAndFlush(addonRefund);
    }
}
