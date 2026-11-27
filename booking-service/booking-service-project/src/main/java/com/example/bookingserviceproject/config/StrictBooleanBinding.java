package com.example.bookingserviceproject.config;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;

/**
 * Makes boolean request values strict, for every endpoint: a boolean query
 * parameter, path variable or header accepts only exactly {@code true} or
 * {@code false}. Spring's default also accepts e.g. {@code yes}, {@code on},
 * {@code 1} and {@code TRUE}. Anything else fails, which
 * {@code GlobalExceptionHandler} answers with 400. A missing or empty value
 * with a {@code defaultValue} gets the default; an empty value without one is
 * refused too (Spring's default would give null). Request bodies are read by
 * Jackson and are not affected.
 * <p>
 * A property editor, not a converter: when a converter refuses a value, Spring
 * falls back to its lenient default editor. A registered editor is used instead
 * of both.
 */
@ControllerAdvice
public class StrictBooleanBinding {

    /**
     * Registers the strict editor for {@code boolean} and {@code Boolean} on every request.
     *
     * @param binder the binder of the request's values
     */
    @InitBinder
    public void registerStrictBoolean(WebDataBinder binder){
        binder.registerCustomEditor(boolean.class, new StrictBooleanEditor());
        binder.registerCustomEditor(Boolean.class, new StrictBooleanEditor());
    }

    /**
     * Reads exactly "true" or "false", and refuses everything else.
     */
    private static final class StrictBooleanEditor extends PropertyEditorSupport {
        private static final String TRUE = "true";
        private static final String FALSE = "false";

        @Override
        public void setAsText(String text){
            if (TRUE.equals(text)) setValue(true);
            else if (FALSE.equals(text)) setValue(false);
            else throw new IllegalArgumentException("Only 'true' or 'false' is accepted");
        }
    }
}
