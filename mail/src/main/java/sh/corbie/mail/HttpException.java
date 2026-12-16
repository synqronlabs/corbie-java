package sh.corbie.mail;

import sh.corbie.mail.exception.CorbieException;

import java.time.Duration;

/**
 * A refusal from the Corbie HTTPS submission endpoint.
 *
 * <p>{@link #code()} is the stable problem code from the response body, for
 * example {@code not_permitted}, {@code rate_limited}, or
 * {@code message_too_large}. {@link #detail()} is the human-readable message
 * and is not stable. When the mail server made the decision,
 * {@link #smtpResponse()} and {@link #smtp()} carry its reply.
 */
public class HttpException extends CorbieException {
    private final int statusCode;
    private final String code;
    private final String detail;
    private final Duration retryAfter;
    private final SmtpResponse smtpResponse;
    private final SmtpException smtp;

    /**
     * Creates an HTTPS submission refusal.
     *
     * @param statusCode the HTTP status code
     * @param code the stable machine-readable problem code, or {@code null}
     * @param detail the human-readable detail, or {@code null}
     * @param retryAfter the server-requested retry delay, or {@code null}
     * @param smtpResponse the underlying SMTP reply, or {@code null}
     */
    public HttpException(int statusCode, String code, String detail, Duration retryAfter,
                         SmtpResponse smtpResponse) {
        this(statusCode, code, detail, retryAfter, smtpResponse,
                smtpException(smtpResponse, null));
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
    public HttpException(int statusCode, String code, String detail, Duration retryAfter,
                         SmtpResponse smtpResponse, String smtpEnhancedCode) {
        this(statusCode, code, detail, retryAfter, smtpResponse,
                smtpException(smtpResponse, smtpEnhancedCode));
    }

    private HttpException(int statusCode, String code, String detail, Duration retryAfter,
                          SmtpResponse smtpResponse, SmtpException smtp) {
        super(message(statusCode, code, detail, smtpResponse), smtp);
        this.statusCode = statusCode;
        this.code = code == null ? "" : code;
        this.detail = detail;
        this.retryAfter = retryAfter == null ? Duration.ZERO : retryAfter;
        this.smtpResponse = smtpResponse;
        this.smtp = smtp;
    }

    private static SmtpException smtpException(SmtpResponse response, String explicitEnhanced) {
        if (response == null) {
            return null;
        }
        String enhanced = explicitEnhanced;
        if (enhanced == null || enhanced.isEmpty()) {
            enhanced = response.enhancedStatus().map(EnhancedStatus::code).orElse(null);
        }
        return new SmtpException(response.code(), enhanced, response.message());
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
     * Returns the stable machine-readable problem code.
     *
     * @return the problem code, never {@code null}
     */
    public String code() {
        return code;
    }

    /**
     * Returns the human-readable explanation, when provided.
     *
     * @return the detail, or {@code null}
     */
    public String detail() {
        return detail;
    }

    /**
     * Returns the server-requested delay before retrying, or
     * {@link Duration#ZERO} when absent.
     *
     * @return the retry delay
     */
    public Duration retryAfter() {
        return retryAfter;
    }

    /**
     * Whether the request may succeed if retried later. Rate limits (429) and
     * server-side failures (5xx) are retryable.
     *
     * @return {@code true} when retryable
     */
    public boolean retryable() {
        return statusCode == 429 || statusCode >= 500;
    }

    /**
     * Whether the refusal is permanent. Retrying the same request will not
     * succeed without fixing the request or sender identity.
     *
     * @return {@code true} when permanent
     */
    public boolean permanent() {
        if (smtp != null) {
            return smtp.code() != null && smtp.code() >= 500 && smtp.code() < 600;
        }
        return statusCode >= 400 && statusCode < 500 && statusCode != 429;
    }

    /**
     * The SMTP server reply, when the HTTPS submission response carried one.
     *
     * @return the SMTP response, or {@code null}
     */
    public SmtpResponse smtpResponse() {
        return smtpResponse;
    }

    /**
     * The underlying SMTP refusal, when the HTTPS submission response carried
     * one. Also available through {@link #getCause()}.
     *
     * @return the SMTP exception, or {@code null}
     */
    public SmtpException smtp() {
        return smtp;
    }

    private static String message(int statusCode, String code, String detail,
                                  SmtpResponse smtpResponse) {
        StringBuilder message = new StringBuilder("mail: HTTP submission");
        if (statusCode != 0) {
            message.append(' ').append(statusCode);
        }
        if (code != null && !code.isEmpty()) {
            message.append(' ').append(code);
        }
        if (detail != null && !detail.isEmpty()) {
            message.append(": ").append(detail);
        } else if (smtpResponse != null && smtpResponse.message() != null
                && !smtpResponse.message().isEmpty()) {
            message.append(": ").append(smtpResponse.message());
        }
        return message.toString();
    }
}
