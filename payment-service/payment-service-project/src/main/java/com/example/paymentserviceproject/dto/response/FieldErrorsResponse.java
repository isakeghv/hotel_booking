package com.example.paymentserviceproject.dto.response;

import com.example.paymentserviceproject.dto.FieldError;

import java.util.List;

/**
 * Body of a validation error: {@code {"err": [{"field": "...", "error": "..."}]}}.
 * The component is named {@code err} because that is the JSON key callers read.
 *
 * @param err the fields that failed validation
 */
public record FieldErrorsResponse(List<FieldError> err) {}
