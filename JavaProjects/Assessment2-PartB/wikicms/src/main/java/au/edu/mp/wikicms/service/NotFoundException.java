package au.edu.mp.wikicms.service;

/**
 * Thrown when a page asks for a record that is not in the database.
 *
 * <p>Kept separate from {@link FormValidationException} because the two cases
 * are handled differently: a validation problem sends the form back to the
 * browser, a missing record shows the "not found" page.</p>
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}