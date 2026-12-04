package com.example.authserviceproject.config;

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
            Owns the users' sign-up, sign-in and sessions, and issues the tokens the other services are called with.

            ## Who calls what
            | Access | Meaning |
            |---|---|
            | **Public** | No sign-in needed. |
            | **Signed in** | Any signed-in user: customer, employee, manager or owner (permission level 0–3). |

            The gateway checks the sign-in, lets only the right levels through (otherwise 401 or 403), and adds \
            the headers `X-User-Id` and `X-Session-Id` from the access token. Clients never send them themselves, \
            so they are not shown on the endpoints.

            ## Tokens and sessions
            1. **Sign up:** `POST /auth/signup` creates the user.
            2. **Sign in:** `POST /auth/signin` starts a session, which lasts **7 days**. It returns an \
            **access token**, and sets the **refresh token** in the cookie `refreshToken` (HTTP-only, path `/auth`).
            3. **Access token:** a JWT valid for **15 minutes**. Sent to the other services as \
            `Authorization: Bearer <token>`. It holds the user id, the session id and the permission level.
            4. **Refresh:** `GET /auth/refresh` gives a new access token, as long as the session has not expired. \
            The browser sends the cookie by itself.
            5. **Sign out:** of the current session, or of all the user's sessions. Removes the cookie.

            The Kafka events the auth-service publishes to the other services: \
            [Kafka documentation](/auth/springwolf/asyncapi-ui.html).

            ## Conventions
            - **Responses** are wrapped in an object with one key, e.g. `{"accessToken": "..."}`. The key is named \
            in each endpoint.
            - **Errors** have the key `err`: a message, e.g. `{"err": "Email already in use"}`, or for invalid input a \
            list, e.g. `{"err": [{"field": "email", "error": "Email must be valid email format"}]}`. Messages can be \
            shown to users. Anything unexpected gives 500.
            - **Times** are the server's local time, without a time zone.
            """;

    /**
     * Builds the OpenAPI description of the service: the title, the
     * description, the server requests are sent to, and the tags.
     *
     * @return the OpenAPI description of the service
     */
    @Bean
    public OpenAPI authOpenApi(){
        return new OpenAPI()
                .info(new Info()
                        .title("Auth service API")
                        .version("1.0")
                        .description(DESCRIPTION))
                // Relative, so "Try it out" sends requests through the gateway the page was opened from
                .servers(List.of(new Server().url("/").description("Through the API gateway")))
                .tags(List.of(
                        new Tag().name("Sign up").description("Creating a new user"),
                        new Tag().name("Sign in").description("Starting a session, and getting new access tokens for it"),
                        new Tag().name("Sessions").description("The signed-in user's sessions"),
                        new Tag().name("Sign out").description("Ending one session, or all of the user's sessions")));
    }
}
