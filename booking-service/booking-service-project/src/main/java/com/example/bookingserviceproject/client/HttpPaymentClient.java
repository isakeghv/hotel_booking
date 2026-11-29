package com.example.bookingserviceproject.client;

import com.example.bookingserviceproject.dto.payment.PaymentRequest;
import com.example.bookingserviceproject.dto.payment.PaymentResult;
import com.example.bookingserviceproject.dto.request.CardDetails;
import com.example.bookingserviceproject.exception.PassThroughException;
import com.example.bookingserviceproject.exception.PaymentUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

/**
 * Internal HTTP calls to the payment-service. Its refusals (400 invalid card,
 * 402 declined, 409) are passed on with the same status and message. Anything
 * else (5xx, timeouts, not reachable, an unexpected answer) means the outcome
 * is unknown, and becomes a {@link PaymentUnavailableException}. Never logs card data.
 * <p>
 * The retry and circuit breaker are set in application.properties
 * ({@code resilience4j.*.instances.payment}). They only work when this class
 * is called from another class, as Spring wraps it in a proxy.
 */
@Component
public class HttpPaymentClient implements PaymentClient {
    private static final Logger log = LoggerFactory.getLogger(HttpPaymentClient.class);
    private static final String DEFAULT_REFUSAL = "The payment could not be completed";

    // The refusals the payment-service answers with. They are final answers, so they are passed on and not retried
    private static final Set<HttpStatus> REFUSALS = Set.of(HttpStatus.BAD_REQUEST, HttpStatus.PAYMENT_REQUIRED, HttpStatus.CONFLICT);

    private final RestClient restClient;
    private final JsonMapper jsonMapper;

    /**
     * Creates the client with the HTTP client and JSON mapper it uses.
     *
     * @param paymentRestClient HTTP client with the payment-service's base URL and timeouts
     * @param jsonMapper        mapper used to read the payment-service's error bodies
     */
    public HttpPaymentClient(RestClient paymentRestClient, JsonMapper jsonMapper){
        this.restClient = paymentRestClient;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @CircuitBreaker(name = "payment")
    @Retry(name = "payment")
    public PaymentResult charge(UUID userId, UUID bookingId, int amount, String currency, CardDetails card){
        PaymentRequest paymentRequest = new PaymentRequest(bookingId, userId, amount, currency, card);
        PaymentResult.Result result;
        try {
            result = restClient.post()
                    .uri("/payments")
                    .body(paymentRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, response) -> {
                        throw toException(bookingId, response);
                    })
                    .body(PaymentResult.Result.class);
        } catch (RestClientException e){
            // Timeouts, not reachable, or an unreadable answer
            log.error("Payment-service could not be reached to charge booking {}: {}", bookingId, e.getMessage());
            throw new PaymentUnavailableException("The payment-service could not be reached");
        }

        if (result == null || result.payment() == null || result.payment().paymentId() == null){
            log.error("Payment-service returned no payment for booking {}", bookingId);
            throw new PaymentUnavailableException("The payment-service returned no payment");
        }
        log.info("Booking {} paid with card ending {} (payment {})", bookingId, card.last4(), result.payment().paymentId());
        return result.payment();
    }

    /**
     * Not supported by the payment-service yet: it will get the event
     * {@code payment-booking-save-failed} instead (booking_notes.md, item 26).
     * Until then, this only logs an error, so the payment is refunded by hand.
     *
     * @param bookingId the bookingId of the payment
     */
    @Override
    public void refundFailedBooking(UUID bookingId){
        log.error("Booking {} could not be saved after it was paid, and the payment-service cannot be asked for a refund yet. "
                + "It must be refunded by hand", bookingId);
    }

    /**
     * Converts an error response from the payment-service to the exception
     * thrown to the caller.
     *
     * @param bookingId the booking being charged
     * @param response  the error response
     * @return a {@link PassThroughException} for refusals, otherwise a {@link PaymentUnavailableException}
     * @throws IOException if the status cannot be read
     */
    private RuntimeException toException(UUID bookingId, ClientHttpResponse response) throws IOException {
        HttpStatusCode status = response.getStatusCode();
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        // Checked for null first: Set.of(...).contains(null) throws
        boolean isRefusal = knownStatus != null && REFUSALS.contains(knownStatus);
        if (!isRefusal){
            log.error("Payment-service failed to charge booking {} with status {}", bookingId, status.value());
            return new PaymentUnavailableException("The payment-service failed with status " + status.value());
        }

        String message = readErrorMessage(response);
        log.info("Payment for booking {} refused with status {}: {}", bookingId, status.value(), message);
        return new PassThroughException(status, message);
    }

    /**
     * Reads the message of an error body {@code {"err": "..."}}. Validation
     * errors, where {@code err} is a list, and unreadable bodies get a default message.
     *
     * @param response the error response
     * @return the message to return to the client
     */
    private String readErrorMessage(ClientHttpResponse response){
        try {
            JsonNode err = jsonMapper.readTree(response.getBody()).path("err");
            if (err.isString()) return err.asString();
        } catch (IOException | JacksonException e){
            log.warn("Could not read the error body from the payment-service: {}", e.getMessage());
        }
        return DEFAULT_REFUSAL;
    }
}
