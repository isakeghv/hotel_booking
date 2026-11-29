package com.example.paymentserviceproject.dto.response;

/**
 * Body of every error with one message: {@code {"err": "..."}}. The component is
 * named {@code err} because that is the JSON key callers read.
 *
 * @param err the error message
 */
public record ErrorMessageResponse(String err) {}
