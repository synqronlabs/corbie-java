package sh.corbie.mail.exception;

/**
 * Base exception for all Corbie SDK errors.
 */
public class CorbieException extends RuntimeException {
    /**
     * Creates an exception with the given detail message.
     *
     * @param message the detail message
     */
    public CorbieException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given detail message and cause.
     *
     * @param message the detail message
     * @param cause the underlying cause
     */
    public CorbieException(String message, Throwable cause) {
        super(message, cause);
    }
}
