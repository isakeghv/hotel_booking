package com.example.paymentserviceproject.exception;

import com.example.paymentserviceproject.dto.FieldError;
import com.example.paymentserviceproject.dto.response.ErrorMessageResponse;
import com.example.paymentserviceproject.dto.response.FieldErrorsResponse;
import com.example.paymentserviceproject.utils.ClientResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.ArrayList;
import java.util.List;

/**
 * Translates exceptions thrown by controllers and services into JSON error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    // The database or Redis failed. The caller is not told more
    private static final String PAYMENT_TEMPORARILY_UNAVAILABLE = "The payment could not be processed right now";
    private static final String PAYMENT_FAILED_UNEXPECTEDLY = "The payment could not be processed";

    /**
     * Handles request bodies that fail Bean Validation.
     *
     * @param ex the validation exception
     * @return a 400 response with the list of field errors under the key {@code err}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<FieldErrorsResponse> handleValidation(MethodArgumentNotValidException ex){
        // Only the field's name and the generic message: never the rejected value, which may be card data
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(springFieldError -> new FieldError(springFieldError.getField(), springFieldError.getDefaultMessage()))
                .toList();
        return ClientResponse.invalidFields(fieldErrors);
    }

    /**
     * Handles path variables, query parameters and headers that fail Bean
     * Validation, e.g. {@code @Min(1)} on a page number.
     *
     * @param ex the validation exception
     * @return a 400 response with the list of errors under the key {@code err}, the same shape as an invalid body
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<FieldErrorsResponse> handleParameterValidation(HandlerMethodValidationException ex){
        List<FieldError> fieldErrors = new ArrayList<>();
        for (ParameterValidationResult validationResult : ex.getParameterValidationResults()){
            String parameterName = validationResult.getMethodParameter().getParameterName();
            for (MessageSourceResolvable resolvableError : validationResult.getResolvableErrors()){
                FieldError fieldError = new FieldError(parameterName, resolvableError.getDefaultMessage());
                fieldErrors.add(fieldError);
            }
        }
        return ClientResponse.invalidFields(fieldErrors);
    }

    /**
     * Handles requests for resources that do not exist.
     *
     * @param ex the exception thrown when no resource was found
     * @return a 404 response with a generic not found message under the key {@code err}
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorMessageResponse> handleNotFound(NoResourceFoundException ex){
        return ClientResponse.notFound("Requested resource not found");
    }

    /**
     * Handles request bodies that cannot be read. Distinguishes a field with the wrong data type, a missing required field, and any other malformed JSON.
     *
     * @param ex the exception thrown when the body could not be parsed
     * @return a 400 response describing the problem under the key {@code err}
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorMessageResponse> handleBadJson(HttpMessageNotReadableException ex){
        String errorMessage;
        if (ex.getCause() instanceof InvalidFormatException invalidFormat && !invalidFormat.getPath().isEmpty()){
            String fieldName = invalidFormat.getPath().getFirst().getPropertyName();
            String dataType = invalidFormat.getTargetType().getSimpleName();
            errorMessage = "Field '" + fieldName + "' must be valid " + dataType;
        } else if (ex.getCause() instanceof MismatchedInputException mismatchedInput && !mismatchedInput.getPath().isEmpty()) {
            String fieldName = mismatchedInput.getPath().getFirst().getPropertyName();
            errorMessage = "Field '" + fieldName + "' is required.";
        } else{
            errorMessage = "Malformed json request body";
        }
        return ClientResponse.badRequest(errorMessage);
    }

    /**
     * Handles {@link InvalidCardException}: a well-formed card that failed a card check.
     *
     * @param ex the thrown exception
     * @return a 400 response with the generic message
     */
    @ExceptionHandler(InvalidCardException.class)
    public ResponseEntity<ErrorMessageResponse> handleInvalidCard(InvalidCardException ex){
        return ClientResponse.badRequest(ex.getMessage());
    }

    /**
     * Handles {@link CardDeclinedException}.
     *
     * @param ex the thrown exception
     * @return a 402 response with the generic message
     */
    @ExceptionHandler(CardDeclinedException.class)
    public ResponseEntity<ErrorMessageResponse> handleCardDeclined(CardDeclinedException ex){
        return ClientResponse.paymentRequired(ex.getMessage());
    }

    /**
     * Handles {@link ConflictException}.
     *
     * @param e the thrown exception
     * @return a 409 response with the exception message
     */
    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorMessageResponse> handleConflictException(ConflictException e){
        return ClientResponse.conflict(e.getMessage());
    }

    /**
     * Handles the database or Redis failing, including the database being down
     * when a transaction starts or failing to commit it. Before the charge
     * (taking the lock, inserting the payment) nothing was charged. A failed
     * commit after an approved charge leaves the card charged without a payment
     * row (see edgecase-notes.md, 2).
     *
     * @param ex the thrown exception
     * @return a 503 response with a generic message
     */
    @ExceptionHandler({DataAccessException.class, CannotCreateTransactionException.class,
            TransactionSystemException.class})
    public ResponseEntity<ErrorMessageResponse> handleStorageFailure(RuntimeException ex){
        log.error("Payment storage failed (database or Redis)", ex);
        return ClientResponse.serviceUnavailable(PAYMENT_TEMPORARILY_UNAVAILABLE);
    }

    /**
     * Handles {@link InternalServerException}.
     *
     * @param e the thrown exception
     * @return a 500 response with the exception message
     */
    @ExceptionHandler(InternalServerException.class)
    public ResponseEntity<ErrorMessageResponse> handleInternalServerException(InternalServerException e){
        return ClientResponse.internalServerErr(e.getMessage());
    }

    /**
     * Handles {@link NotFoundException}.
     *
     * @param e the thrown exception
     * @return a 404 response with the exception message
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorMessageResponse> handleNotFoundException(NotFoundException e){
        return ClientResponse.notFound(e.getMessage());
    }

    /**
     * Handles {@link UnauthorizedException}.
     *
     * @param e the thrown exception
     * @return a 403 response with the exception message
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorMessageResponse> handleUnauthorizedException(UnauthorizedException e){
        return ClientResponse.unAuthorized(e.getMessage());
    }

    /**
     * Handles {@link UnauthenticatedException}.
     *
     * @param e the thrown exception
     * @return a 401 response with the exception message
     */
    @ExceptionHandler(UnauthenticatedException.class)
    public ResponseEntity<ErrorMessageResponse> handleUnauthenticatedException(UnauthenticatedException e){
        return ClientResponse.unAuthenticated(e.getMessage());
    }

    /**
     * Handles {@link ServiceUnavailableException}.
     *
     * @param e the thrown exception
     * @return a 503 response with the exception message
     */
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorMessageResponse> handleServiceUnavailableException(ServiceUnavailableException e){
        return ClientResponse.serviceUnavailable(e.getMessage());
    }

    /**
     * Handles {@link PassThroughException}: another service's refusal, passed on unchanged.
     *
     * @param e the thrown exception
     * @return a response with the other service's status and message
     */
    @ExceptionHandler(PassThroughException.class)
    public ResponseEntity<ErrorMessageResponse> handlePassThroughException(PassThroughException e){
        return ClientResponse.status(e.getStatus(), e.getMessage());
    }

    /**
     * Handles requests without a required header. A missing {@code X-User-Id}
     * means the request did not come through the gateway as a signed-in user.
     *
     * @param ex the exception thrown when the header is missing
     * @return a 401 response if {@code X-User-Id} is missing, otherwise a 400 response
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorMessageResponse> handleMissingHeader(MissingRequestHeaderException ex){
        if ("X-User-Id".equalsIgnoreCase(ex.getHeaderName())) return ClientResponse.unAuthenticated("You must be signed in");
        return ClientResponse.badRequest("Header '" + ex.getHeaderName() + "' is required");
    }

    /**
     * Handles requests without a required query parameter, e.g. the staff list's {@code date}.
     *
     * @param ex the exception thrown when the parameter is missing
     * @return a 400 response naming the missing parameter
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorMessageResponse> handleMissingParameter(MissingServletRequestParameterException ex){
        return ClientResponse.badRequest("'" + ex.getParameterName() + "' is required");
    }

    /**
     * Handles a path variable, query parameter or header that cannot be
     * converted to its type, e.g. an invalid UUID.
     *
     * @param ex the exception thrown when the value could not be converted
     * @return a 400 response naming the invalid value
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorMessageResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex){
        return ClientResponse.badRequest("'" + ex.getName() + "' has an invalid value");
    }

    /**
     * Handles everything no other handler covers, without leaking details such
     * as the stack trace. Spring's own errors (e.g. 405 method not allowed,
     * 415 unsupported media type) keep their status.
     *
     * @param ex the exception
     * @return a response with Spring's status for its own errors, otherwise a 500 response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessageResponse> handleUnexpected(Exception ex){
        if (ex instanceof ErrorResponse errorResponse){
            String detail = errorResponse.getBody().getDetail();
            return ClientResponse.status(errorResponse.getStatusCode(), detail != null ? detail : "The request could not be completed");
        }
        log.error("Unexpected error", ex);
        return ClientResponse.internalServerErr(PAYMENT_FAILED_UNEXPECTEDLY);
    }
}
