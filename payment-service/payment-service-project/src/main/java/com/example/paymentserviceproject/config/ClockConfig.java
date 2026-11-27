package com.example.paymentserviceproject.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Configuration providing the clock the application reads the current time from.
 */
@Configuration
public class ClockConfig {

    /**
     * Creates the clock for every "now" in the application, e.g. the card's
     * expiry check and when a payment attempt started. It is the system clock in
     * the server's time zone. Reading the time from it, instead of calling
     * {@code now()} without it, lets tests set the time.
     *
     * @return the clock
     */
    @Bean
    public Clock clock(){
        return Clock.systemDefaultZone();
    }
}
