package sh.corbie.mail.webhook;

import sh.corbie.mail.exception.CorbieException;

/**
 * A signed Corbie endpoint call could not be verified.
 */
public class WebhookException extends CorbieException {
    /**
     * Creates an exception with the given message.
     *
     * @param message the detail message
     */
    public WebhookException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public WebhookException(String message, Throwable cause) {
        super(message, cause);
    }
}
