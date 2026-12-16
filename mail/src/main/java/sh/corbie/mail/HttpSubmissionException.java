package sh.corbie.mail;

import java.time.Duration;

/**
 * An {@link HttpException} refusal returned by the Corbie HTTPS submission
 * endpoint.
 *
 * <p>This is the concrete exception thrown by the HTTPS submission transport;
 * catching either {@code HttpSubmissionException} or its parent
 * {@link HttpException} works.
 */
public final class HttpSubmissionException extends HttpException {
    /**
     * Creates an HTTPS submission refusal.
     *
     * @param statusCode the HTTP status code
     * @param code the stable machine-readable problem code, or {@code null}
     * @param detail the human-readable detail, or {@code null}
     * @param retryAfter the server-requested retry delay, or {@code null}
     * @param smtpResponse the underlying SMTP reply, or {@code null}
     */
    public HttpSubmissionException(int statusCode, String code, String detail, Duration retryAfter,
                                   SmtpResponse smtpResponse) {
        super(statusCode, code, detail, retryAfter, smtpResponse);
    }

    /**
     * Creates an HTTPS submission refusal with an explicit SMTP enhanced status
     * code.
     *
     * @param statusCode the HTTP status code
     * @param code the stable machine-readable problem code, or {@code null}
     * @param detail the human-readable detail, or {@code null}
     * @param retryAfter the server-requested retry delay, or {@code null}
     * @param smtpResponse the underlying SMTP reply, or {@code null}
     * @param smtpEnhancedCode the RFC 3463 enhanced status code supplied by the response, or {@code null}
     */
    public HttpSubmissionException(int statusCode, String code, String detail, Duration retryAfter,
                                   SmtpResponse smtpResponse, String smtpEnhancedCode) {
        super(statusCode, code, detail, retryAfter, smtpResponse, smtpEnhancedCode);
    }
}
