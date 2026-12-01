package com.example.paymentserviceproject.cache;

import java.util.UUID;
import java.util.concurrent.ScheduledFuture;

/**
 * A booking's payment lock while it is held: what is needed to release it.
 *
 * @param bookingId the locked booking
 * @param lockToken the token that proves this holder took the lock
 * @param renewal   the task that keeps the lock alive while it is held; cancelled on release
 */
public record HeldPaymentLock(UUID bookingId, String lockToken, ScheduledFuture<?> renewal) {}
