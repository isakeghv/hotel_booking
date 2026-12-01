package com.example.paymentserviceproject.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

/**
 * Configuration providing the scheduler that keeps held payment locks alive.
 * The scheduler is also an {@code Executor}, so Spring Boot no longer creates its
 * {@code applicationTaskExecutor}; nothing here uses it (no {@code @Async}). If
 * that changes, set {@code spring.task.execution.mode=force}.
 */
@Configuration
public class PaymentLockSchedulerConfig {

    // Renewals are short Redis calls, so a few threads serve many held locks
    private static final int RENEWAL_POOL_SIZE = 4;
    private static final String RENEWAL_THREAD_PREFIX = "payment-lock-renewal-";

    /**
     * Creates the scheduler that renews held payment locks. Spring starts it and
     * shuts it down with the application. It keeps running after the context
     * starts closing, so locks held by in-flight charges and refunds keep renewing
     * while the web server and the Kafka listeners finish their work.
     *
     * @return the scheduler
     */
    @Bean
    public ThreadPoolTaskScheduler paymentLockRenewalScheduler(){
        ThreadPoolTaskScheduler renewalScheduler = new ThreadPoolTaskScheduler();
        renewalScheduler.setPoolSize(RENEWAL_POOL_SIZE);
        renewalScheduler.setThreadNamePrefix(RENEWAL_THREAD_PREFIX);
        renewalScheduler.setAcceptTasksAfterContextClose(true);
        return renewalScheduler;
    }
}
