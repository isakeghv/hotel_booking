package com.example.bookingserviceproject.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration of the Swagger (OpenAPI) documentation: the description of
 * the service, and the tags the endpoints are grouped by.
 */
@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            Owns the guests' carts, bookings and cancellations, and coordinates the other services: the \
            inventory-service holds the rooms, the payment-service charges and refunds, and the \
            notification-service emails the guest.

            ## Who calls what
            | Access | Meaning |
            |---|---|
            | **Customer** | A signed-in customer (permission level 0). Only works on their own cart and bookings. |
            | **Staff** | Employee, manager or owner (permission level 1–3). Works on any booking. |

            The gateway checks the sign-in, lets only the right levels through (otherwise 401 or 403), and adds \
            the header `X-User-Id` with the caller's id. Clients never send it themselves, so it is not shown \
            on the endpoints.

            ## Booking flow
            1. **Cart:** the customer adds rooms (`POST /booking/cart/rooms`), which the inventory-service holds. \
            Extras are set per room. The cart expires about **25 minutes** after its first room was added.
            2. **Confirm:** `POST /booking/confirm` with the card details charges the cart's total and saves the \
            booking. A second confirm while the first runs gets 409, so a double click never pays twice.
            3. **My bookings:** upcoming, previous and cancelled bookings, and the details of one.
            4. **Cancel:** a whole booking, one room or one extra, only before the booking starts. Refunds are \
            decided by the payment-service (full refund up to 48 hours before the start).
            5. **Staff:** see bookings by date or by user, cancel any upcoming booking, and check guests in and out.

            The Kafka events the booking-service publishes to the other services: \
            [Kafka documentation](/booking/springwolf/asyncapi-ui.html).

            ## Conventions
            - **Responses** are wrapped in an object with one key, e.g. `{"cart": {...}}`. The key is named in each \
            endpoint.
            - **Errors** have the key `err`: a message, e.g. `{"err": "Booking not found"}`, or for invalid input a \
            list, e.g. `{"err": [{"field": "amount", "error": "Amount must be between 1 and 10"}]}`. Messages can \
            be shown to users. Anything unexpected gives 500.
            - **Dates** in requests are `YYYY-MM-DD`. Check-in and check-out in responses are local hotel time \
            (check-in 15:00, check-out 12:00). Times such as `expiresAt` and `cancelledAt` are UTC.
            - **Prices** are whole USD, calculated by the server.
            """;

    /**
     * @return the OpenAPI description of the service
     */
    @Bean
    public OpenAPI bookingOpenApi(){
        return new OpenAPI()
                .info(new Info()
                        .title("Booking service API")
                        .version("1.0")
                        .description(DESCRIPTION))
                // Relative, so "Try it out" sends requests through the gateway the page was opened from
                .servers(List.of(new Server().url("/").description("Through the API gateway")))
                .tags(List.of(
                        new Tag().name("Cart").description("The customer's cart: rooms and extras held while they book"),
                        new Tag().name("Bookings").description("Confirming a booking, and the customer's own bookings and cancellations"),
                        new Tag().name("Staff bookings").description("Any booking, for staff: by date, by user, details and cancelling"),
                        new Tag().name("Registration").description("Checking guests in and out of booked rooms, for staff")));
    }
}
