package com.example.paymentserviceproject.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration of the Swagger (OpenAPI) documentation: the description of
 * the service, and the tag the endpoint is grouped by.
 */
@Configuration
public class OpenApiConfig {

    private static final String TITLE = "Payment service API";
    private static final String VERSION = "1.0";
    private static final String DESCRIPTION = """
            Charges bookings for the booking-service, and refunds them when the booking-service reports a \
            cancellation or a booking that could not be saved after the payment. Refunds arrive as Kafka events, \
            so the only HTTP endpoint is the charge.

            The Kafka events the payment-service consumes: \
            [Kafka documentation](/payment/springwolf/asyncapi-ui.html).

            ## Who calls it
            **Only the booking-service**, on the internal network. The API gateway only routes this \
            documentation, not the endpoint, and no sign-in header is used.

            ## Charging
            - A booking is never charged twice. A charge is checked against the booking's **latest** payment: \
            none, or refunded as a whole → a new payment (201); the same amount and currency → that payment \
            again (200), no new charge; another amount → 409.
            - A charge of the same booking that is still running gives 409 at once.
            - A failed charge (invalid or declined card) stores nothing, so it never blocks a new attempt.

            ## Test cards
            The payment provider is simulated. The card checks are real (Luhn checksum, Visa, Mastercard or \
            American Express, security code length, expiry), and the card number decides the outcome:
            | Card number | Outcome |
            |---|---|
            | `4000000000000002` | Declined (402) |
            | `4000000000009995` | Insufficient funds: declined (402), the same answer |
            | `4000000000000119` | Succeeds after 15 seconds, longer than the booking-service waits |
            | Any other valid card, e.g. `4242424242424242` | Succeeds |

            ## Conventions
            - **Responses** are wrapped in an object with one key: `{"payment": {...}}`.
            - **Errors** have the key `err`: a message, e.g. `{"err": "Your card was declined"}`, or for invalid \
            fields a list, e.g. `{"err": [{"field": "card.cvc", "error": "is not valid"}]}`. Card errors are \
            generic: they never say which check failed or why a card was declined.
            - **Amounts** are whole USD.
            - **Card data** is never logged or stored. Only the card's last 4 digits are stored.
            """;

    // Relative, so "Try it out" sends requests to the host the page was opened from. Through the gateway it
    // cannot reach POST /payments, which has no gateway route: only the documentation does
    private static final String SERVER_URL = "/";
    private static final String SERVER_DESCRIPTION = "The host this page was opened from. \"Try it out\" only works directly on the payment-service, not through the API gateway";

    private static final String PAYMENTS_TAG = "Payments";
    private static final String PAYMENTS_TAG_DESCRIPTION = "Charging a booking, for the booking-service";

    /**
     * @return the OpenAPI description of the service
     */
    @Bean
    public OpenAPI paymentOpenApi(){
        Info serviceInfo = new Info()
                .title(TITLE)
                .version(VERSION)
                .description(DESCRIPTION);
        Server internalServer = new Server()
                .url(SERVER_URL)
                .description(SERVER_DESCRIPTION);
        Tag paymentsTag = new Tag()
                .name(PAYMENTS_TAG)
                .description(PAYMENTS_TAG_DESCRIPTION);
        return new OpenAPI()
                .info(serviceInfo)
                .servers(List.of(internalServer))
                .tags(List.of(paymentsTag));
    }
}
