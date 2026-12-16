package sh.corbie.mail;

import sh.corbie.mail.exception.CorbieException;

/**
 * Thrown when an SMTP conversation fails or a required capability is missing.
 */
public class SmtpException extends CorbieException {
    private final Integer code;
    private final String enhancedCode;
    private final SmtpResponse response;

    /**
     * Creates an exception with the given detail message.
     *
     * @param message the detail message
     */
    public SmtpException(String message) {
        super(message);
        this.code = null;
        this.enhancedCode = null;
        this.response = null;
    }

    /**
     * Creates an exception with the given detail message and cause.
     *
     * @param message the detail message
     * @param cause the underlying cause
     */
    public SmtpException(String message, Throwable cause) {
        super(message, cause);
        this.code = null;
        this.enhancedCode = null;
        this.response = null;
    }

    /**
     * Creates an exception carrying an SMTP server refusal.
     *
     * @param code the three-digit SMTP reply code
     * @param enhancedCode the RFC 3463 enhanced status code, or {@code null}
     * @param message the server reply text
     */
    public SmtpException(int code, String enhancedCode, String message) {
        super(message);
        this.code = code;
        this.enhancedCode = enhancedCode;
        this.response = new SmtpResponse(code, message);
    }

    /** the three-digit SMTP reply code, or {@code null} */
    public Integer code() {
        return code;
    }

    /** the RFC 3463 enhanced status code, or {@code null} */
    public String enhancedCode() {
        return enhancedCode;
    }

    /** the SMTP server reply, or {@code null} */
    public SmtpResponse response() {
        return response;
    }
}
