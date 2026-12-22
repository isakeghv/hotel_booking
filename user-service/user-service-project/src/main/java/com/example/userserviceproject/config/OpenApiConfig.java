package com.example.userserviceproject.config;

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
            Owns the users' profiles: name, email, phone number and whether the account is active. A profile is \
            created when the auth-service publishes that a new user has registered.

            The Kafka events the user-service consumes from the other services: \
            [Kafka documentation](/users/springwolf/asyncapi-ui.html).

            ## Who calls what
            | Access | Meaning |
            |---|---|
            | **Internal** | Other services only, inside the Docker network. Not reachable through the gateway. |
            | **Staff** | Employee, manager or owner (permission level 1–3), through the gateway. |

            The gateway checks the sign-in, and adds the header `X-Permission-Level` with the caller's level. Clients \
            never send it themselves, so it is not shown on the endpoints. "Try it out" from the gateway does not \
            reach the internal endpoints.

            ## Conventions
            - **Responses** are wrapped in an object with one key, e.g. `{"user": {...}}`. The key is named in each \
            endpoint. The exceptions are `POST /users/basic`, which returns the users by id, and `GET /users`, which \
            returns a list, both without a key.
            - **Errors** have the key `err`: a message, e.g. `{"err": "user not found"}`, or for invalid input a \
            list, e.g. `{"err": [{"field": "userIds", "error": "Between 1 and 30 user ids must be given"}]}`.
            """;

    /**
     * @return the OpenAPI description of the service
     */
    @Bean
    public OpenAPI userOpenApi(){
        return new OpenAPI()
                .info(new Info()
                        .title("User service API")
                        .version("1.0")
                        .description(DESCRIPTION))
                // Relative, so "Try it out" sends requests to the host the page was opened from
                .servers(List.of(new Server().url("/").description("The host the page was opened from")))
                .tags(List.of(
                        new Tag().name("Users").description("Looking up users' basic and contact information for other services, and listing users for staff")));
    }
}
