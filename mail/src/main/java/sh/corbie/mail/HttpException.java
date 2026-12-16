package sh.corbie.mail;

import sh.corbie.mail.exception.CorbieException;

import java.time.Duration;

/**
 * A refusal from the Corbie HTTPS submission endpoint.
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
        this(statusCode, code, detail, retryAfter, smtpResponse, null);
    }

    /**
     * Creates an HTTPS submission refusal with an explicit SMTP enhanced status code.
     *
     * @param statusCode the HTTP status code
     * @param code the stable machine-readable problem code, or {@code null}
     * @param detail the human-readable detail, or {@code null}
     * @param retryAfter the server-requested retry delay, or {@code null}
     * @param smtpResponse the underlying SMTP reply, or {@code null}
     * @param smtpEnhancedCode the RFC 3463 enhanced status code, or {@code null}
     */
    public HttpException(int statusCode, String code, String detail, Duration retryAfter,
                         SmtpResponse smtpResponse, String smtpEnhancedCode) {
        super(message(statusCode, code, detail, smtpResponse),
                smtpException(smtpResponse, smtpEnhancedCode));
        this.statusCode = statusCode;
        this.code = code == null ? "" : code;
        this.detail = detail;
        this.retryAfter = retryAfter == null ? Duration.ZERO : retryAfter;
        this.smtpResponse = smtpResponse;
        this.smtp = smtpException(smtpResponse, smtpEnhancedCode);
    }

    private static SmtpException smtpException(SmtpResponse response, String explicitEnhanced) {
        if (response == null) {
            return null;
        }
        String enhanced = explicitEnhanced;
        if (enhanced == null || enhanced.isEmpty()) {
            java.util.Optional<EnhancedStatus> parsed = response.enhancedStatus();
            enhanced = parsed.isPresent() ? parsed.get().code() : null;
        }
        return new SmtpException(response.code(), enhanced, response.message());
    }

    /** the HTTP response status */
    public int statusCode() {
        return statusCode;
    }

    /** the stable machine-readable problem code */
    public String code() {
        return code;
    }

    /** the human-readable explanation, or {@code null} */
    public String detail() {
        return detail;
    }

    /** the server-requested retry delay, or {@link Duration#ZERO} when absent */
    public Duration retryAfter() {
        return retryAfter;
    }

    /** whether the request may succeed if retried later */
    public boolean retryable() {
        return statusCode == 429 || statusCode >= 500;
    }

    /** whether the refusal is permanent */
    public boolean permanent() {
        if (smtp != null) {
            return smtp.code() != null && smtp.code() >= 500 && smtp.code() < 600;
        }
        return statusCode >= 400 && statusCode < 500 && statusCode != 429;
    }

    /** the SMTP server reply, or {@code null} */
    public SmtpResponse smtpResponse() {
        return smtpResponse;
    }

    /** the underlying SMTP refusal, or {@code null} */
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
