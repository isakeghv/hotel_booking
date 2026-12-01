package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.ItemRefund;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.ItemRefundRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * The room-specific side of refunding a cancelled room (with its extras): the
 * room's refund table and its refunded flag. The flow itself is in
 * {@link PartRefundService}.
 */
@Service
public class ItemRefundService implements PartRefundKind {

    private final PartRefundService partRefundService;
    private final ItemRefundRepository itemRefundRepository;
    private final RefundedCache refundedCache;

    /**
     * @param partRefundService    refunds a cancelled room or extra
     * @param itemRefundRepository the refunded rooms
     * @param refundedCache        remembers refunds made by earlier tries
     */
    public ItemRefundService(PartRefundService partRefundService, ItemRefundRepository itemRefundRepository,
                             RefundedCache refundedCache){
        this.partRefundService = partRefundService;
        this.itemRefundRepository = itemRefundRepository;
        this.refundedCache = refundedCache;
    }

    /**
     * Refunds a cancelled room if the 48 h rule allows it and something is left
     * of the payment. This service supplies the room's steps to the shared flow.
     *
     * @param itemCancelledEvent the cancellation, with every field present and valid
     * @see PartRefundService#refundCancelledPart(PartCancelledEvent, PartRefundKind)
     */
    public void refundCancelledItem(ItemCancelledEvent itemCancelledEvent){
        partRefundService.refundCancelledPart(itemCancelledEvent, this);
    }

    /**
     * @param partId the room's id
     * @return true if the room already has its own refund record
     */
    @Override
    public boolean isRefundRecorded(UUID partId){
        return itemRefundRepository.existsById(partId);
    }

    /**
     * @param partId the room's id
     * @return the amount an earlier try refunded but could not record, or empty
     */
    @Override
    public Optional<Integer> earlierRefundAmount(UUID partId){
        return refundedCache.refundedItemAmount(partId);
    }

    /**
     * @param partId       the refunded room's id
     * @param refundAmount the amount refunded
     */
    @Override
    public void rememberRefundAmount(UUID partId, int refundAmount){
        refundedCache.markItemRefunded(partId, refundAmount);
    }

    /**
     * Saves the room's refund record at once, so a refused row throws here.
     *
     * @param partCancelledEvent the room's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     * @param recordedAt         when the refund was recorded
     */
    @Override
    public void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount,
                                 Instant recordedAt){
        ItemRefund itemRefund = new ItemRefund(partCancelledEvent.partId(), paidPayment, refundAmount,
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline(), recordedAt);
        itemRefundRepository.saveAndFlush(itemRefund);
    }
}
