package sh.corbie.mail.feedback;

import sh.corbie.mail.internal.Java8;

import sh.corbie.mail.exception.CorbieException;

/**
 * A non-success response from the Corbie feedback service.
 *
 * <p>Branch on {@link #statusCode()} rather than on the human-readable
 * {@link #detail()}. {@link #retryable()} reports whether the request may
 * succeed if retried later.
 */
public final class FeedbackException extends CorbieException {
    /** The HTTP response status. */
    private final int statusCode;
    /** The service's error message, or {@code null} when none was returned. */
    private final String detail;

    /**
     * Creates an exception for a non-success response.
     *
     * @param statusCode the HTTP response status
     * @param detail     the service's error message, or {@code null} when none was returned
     */
    public FeedbackException(int statusCode, String detail) {
        super(message(statusCode, detail));
        this.statusCode = statusCode;
        this.detail = detail;
    }

    /**
     * Returns the HTTP response status.
     *
     * @return the HTTP status code
     */
    public int statusCode() {
        return statusCode;
    }

    /**
     * Returns the service's error message, or {@code null} when none was returned.
     *
     * @return the service error detail, or {@code null}
     */
    public String detail() {
        return detail;
    }

    /**
     * Whether the request may succeed if retried later. Rate limits (429) and
     * server-side failures (5xx) are retryable.
     *
     * @return {@code true} when the request is retryable
     */
    public boolean retryable() {
        return statusCode == 429 || statusCode >= 500;
    }

    private static String message(int statusCode, String detail) {
        StringBuilder builder = new StringBuilder("HTTP ").append(statusCode);
        if (detail != null && !Java8.isBlank(detail)) {
            builder.append(": ").append(detail);
        }
        return builder.toString();
    }
}
