package au.edu.mp.wikicms.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown by the service layer when submitted data breaks a business rule.
 *
 * <p>It carries one message per invalid field, so the controller can send the
 * form back to the browser with the error printed beside the right input box
 * instead of showing a generic error page.</p>
 */
public class FormValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public FormValidationException(Map<String, String> fieldErrors) {
        super("The form contains invalid values.");
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public FormValidationException(String field, String message) {
        this(Map.of(field, message));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}