package com.example.paymentserviceproject.dto.request;

/**
 * The messages of the request's field checks, shared by the request records.
 * Short, generic texts, so an answer never echoes or describes card data.
 */
public final class ValidationMessages {

    public static final String IS_REQUIRED = "is required";
    public static final String IS_NOT_VALID = "is not valid";

    private ValidationMessages(){}
}
