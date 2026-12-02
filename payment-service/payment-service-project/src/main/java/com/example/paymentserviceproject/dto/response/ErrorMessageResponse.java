package com.example.paymentserviceproject.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Body of every error with one message: {@code {"err": "..."}}. The component is
 * named {@code err} because that is the JSON key callers read.
 *
 * @param err the error message
 */
public record ErrorMessageResponse(
        @Schema(description = "What went wrong. Card errors are generic and can be shown to guests", example = "Your card was declined")
        String err) {}
