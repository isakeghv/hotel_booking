package com.example.paymentserviceproject.utils;

import com.example.paymentserviceproject.dto.FieldError;
import com.example.paymentserviceproject.dto.response.ErrorMessageResponse;
import com.example.paymentserviceproject.dto.response.FieldErrorsResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * Factory methods for building JSON responses with a consistent shape. Successful responses use the
 * typed bodies in {@link com.example.paymentserviceproject.dto.response.Envelopes}. Error responses use
 * {@link ErrorMessageResponse} ({@code {"err": "..."}}), or {@link FieldErrorsResponse} for validation errors.
 */
public class ClientResponse {

    /**
     * Builds a 200 response with the given body, one of the records in
     * {@link com.example.paymentserviceproject.dto.response.Envelopes}.
     *
     * @param body the response body
     * @param <T> the type of the body
     * @return a 200 response with the body
     */
    public static <T> ResponseEntity<T> ok(T body){
        return ResponseEntity.ok(body);
    }

    /**
     * Builds a 201 response with the given body, one of the records in
     * {@link com.example.paymentserviceproject.dto.response.Envelopes}.
     *
     * @param body the response body
     * @param <T> the type of the body
     * @return a 201 response with the body
     */
    public static <T> ResponseEntity<T> created(T body){
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    /**
     * Builds a 204 response without a body.
     *
     * @return a 204 response
     */
    public static ResponseEntity<Void> noContent(){
        return ResponseEntity.noContent().build();
    }

    /**
     * Builds a response with the given status and an error message in the body under the key {@code err}.
     * Every single-message error method uses it.
     *
     * @param status the status of the response
     * @param message the error message
     * @return a response with the status and the error as body
     */
    public static ResponseEntity<ErrorMessageResponse> status(HttpStatusCode status, String message){
        ErrorMessageResponse errorBody = new ErrorMessageResponse(message);
        return ResponseEntity.status(status).body(errorBody);
    }

    /**
     * Builds a 400 response with the list of fields that failed validation under the key {@code err}.
     *
     * @param fieldErrors the fields that failed validation
     * @return a 400 response with the field errors as body
     */
    public static ResponseEntity<FieldErrorsResponse> invalidFields(List<FieldError> fieldErrors){
        FieldErrorsResponse fieldErrorsBody = new FieldErrorsResponse(fieldErrors);
        return ResponseEntity.badRequest().body(fieldErrorsBody);
    }

    public static ResponseEntity<ErrorMessageResponse> badRequest(String message){
        return status(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Builds a 402 response, used when a card was declined.
     *
     * @param message the error message
     * @return a 402 response with the error as body
     */
    public static ResponseEntity<ErrorMessageResponse> paymentRequired(String message){
        return status(HttpStatus.PAYMENT_REQUIRED, message);
    }

    public static ResponseEntity<ErrorMessageResponse> unAuthenticated(String message){
        return status(HttpStatus.UNAUTHORIZED, message);
    }

    public static ResponseEntity<ErrorMessageResponse> unAuthorized(String message){
        return status(HttpStatus.FORBIDDEN, message);
    }

    public static ResponseEntity<ErrorMessageResponse> notFound(String message){
        return status(HttpStatus.NOT_FOUND, message);
    }

    public static ResponseEntity<ErrorMessageResponse> conflict(String message){
        return status(HttpStatus.CONFLICT, message);
    }

    public static ResponseEntity<ErrorMessageResponse> internalServerErr(String message){
        return status(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    /**
     * Builds a 503 response with an error message in the body under the key {@code err}.
     *
     * @param message the error message
     * @return a 503 response with the error as body
     */
    public static ResponseEntity<ErrorMessageResponse> serviceUnavailable(String message){
        return status(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
