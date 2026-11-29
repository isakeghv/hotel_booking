package com.example.paymentserviceproject.messaging;

import com.example.paymentserviceproject.exception.InvalidEventException;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.time.Duration;

/**
 * What happens when a listener throws: the event is tried again, and after the
 * last try it is moved to its dead-letter topic and recorded
 * ({@link FailedRefundRecoverer}). An event that cannot be read is not retried.
 */
@Configuration
public class KafkaErrorConfig {

    // Wait between tries of a failed event
    private static final Duration LISTENER_RETRY_INTERVAL = Duration.ofSeconds(5);
    
    // Tries before an event goes to its dead-letter topic. The tries span about 10
    // s, less than the
    // payment lock can be held (a slow charge: 15 s; a crashed holder: up to 30 s),
    // so an event that
    // only met a busy lock can end in the dead-letter topic (see edgecase-notes.md,
    // 11)
    private static final int LISTENER_ATTEMPTS = 3;

    // The back-off counts the retries after the first try, not the tries
    private static final int RETRIES_AFTER_FIRST_ATTEMPT = LISTENER_ATTEMPTS - 1;
    private static final String DEAD_LETTER_SUFFIX = ".DLT";

    // Lets Kafka choose the partition: the dead-letter topic may have fewer
    // partitions than the original
    private static final int ANY_PARTITION = -1;

    /**
     * Creates the publisher that moves a failed event, unchanged, to
     * {@code <topic>.DLT}.
     *
     * @param kafkaTemplate sends the event
     * @return the dead-letter publisher
     */
    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(KafkaTemplate<String, String> kafkaTemplate) {
        return new DeadLetterPublishingRecoverer(kafkaTemplate, KafkaErrorConfig::deadLetterPartitionFor);
    }

    /**
     * Creates the error handler of the listeners: 3 tries, 5 s apart, then the
     * recoverer. Spring Boot applies it to the listeners.
     *
     * @param failedRefundRecoverer moves the event to its dead-letter topic and
     *                              records it
     * @return the error handler
     */
    @Bean
    public DefaultErrorHandler refundErrorHandler(FailedRefundRecoverer failedRefundRecoverer) {
        long retryIntervalMillis = LISTENER_RETRY_INTERVAL.toMillis();
        FixedBackOff retryBackOff = new FixedBackOff(retryIntervalMillis, RETRIES_AFTER_FIRST_ATTEMPT);
        DefaultErrorHandler refundErrorHandler = new DefaultErrorHandler(failedRefundRecoverer, retryBackOff);

        // Retrying an unreadable event would fail the same way
        refundErrorHandler.addNotRetryableExceptions(InvalidEventException.class);
        return refundErrorHandler;
    }

    private static TopicPartition deadLetterPartitionFor(ConsumerRecord<?, ?> failedRecord, Exception failure) {
        String deadLetterTopic = failedRecord.topic() + DEAD_LETTER_SUFFIX;
        return new TopicPartition(deadLetterTopic, ANY_PARTITION);
    }
}
