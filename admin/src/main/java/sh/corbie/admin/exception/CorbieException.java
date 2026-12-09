package sh.corbie.admin.exception;

/**
 * Base exception for all Corbie SDK errors.
 */
public class CorbieException extends RuntimeException {
    /**
     * Construct an exception with a message.
     *
     * @param message detail message
     */
    public CorbieException(String message) {
        super(message);
    }

    /**
     * Construct an exception with a message and cause.
     *
     * @param message detail message
     * @param cause underlying cause
     */
    public CorbieException(String message, Throwable cause) {
        super(message, cause);
    }
}
