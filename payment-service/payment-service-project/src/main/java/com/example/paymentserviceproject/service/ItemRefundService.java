package com.example.paymentserviceproject.service;

import com.example.paymentserviceproject.cache.RefundedCache;
import com.example.paymentserviceproject.dto.event.ItemCancelledEvent;
import com.example.paymentserviceproject.dto.event.PartCancelledEvent;
import com.example.paymentserviceproject.model.Payment;
import com.example.paymentserviceproject.repository.ItemRefundRepository;
import org.springframework.stereotype.Service;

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
    private final RefundRecordService refundRecordService;
    private final ItemRefundRepository itemRefundRepository;
    private final RefundedCache refundedCache;

    /**
     * @param partRefundService    refunds a cancelled room or extra
     * @param refundRecordService  records refunds that were made
     * @param itemRefundRepository the refunded rooms
     * @param refundedCache        remembers refunds made by earlier tries
     */
    public ItemRefundService(PartRefundService partRefundService, RefundRecordService refundRecordService,
                             ItemRefundRepository itemRefundRepository, RefundedCache refundedCache){
        this.partRefundService = partRefundService;
        this.refundRecordService = refundRecordService;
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
     * @param paidPayment the room's payment
     * @param partId      the room's id
     * @return true if the room was already refunded from this payment
     */
    @Override
    public boolean isRefundRecorded(Payment paidPayment, UUID partId){
        return itemRefundRepository.existsByRefundPaymentAndItemId(paidPayment, partId);
    }

    /**
     * @param paidPayment the room's payment
     * @param partId      the room's id
     * @return the amount an earlier try refunded from this payment but could not record, or empty
     */
    @Override
    public Optional<Integer> earlierRefundAmount(Payment paidPayment, UUID partId){
        return refundedCache.refundedItemAmount(paidPayment, partId);
    }

    /**
     * @param paidPayment  the payment the room was refunded from
     * @param partId       the refunded room's id
     * @param refundAmount the amount refunded
     */
    @Override
    public void rememberRefundAmount(Payment paidPayment, UUID partId, int refundAmount){
        refundedCache.markItemRefunded(paidPayment, partId, refundAmount);
    }

    /**
     * Records the room's refund.
     *
     * @param partCancelledEvent the room's cancellation
     * @param paidPayment        the payment refunded
     * @param refundAmount       what was refunded
     */
    @Override
    public void saveRefundRecord(PartCancelledEvent partCancelledEvent, Payment paidPayment, int refundAmount){
        refundRecordService.recordItemRefund(paidPayment, partCancelledEvent.partId(), refundAmount,
                partCancelledEvent.cancelledAt(), partCancelledEvent.ignoreRefundDeadline());
    }
}
