package sh.corbie.mail;

import java.util.List;
import java.util.Objects;

/**
 * The outcome of a mail submission, over SMTP or HTTPS.
 */
public final class SendResult {
    private final boolean success;
    private final List<RecipientResult> recipients;
    private final String message;
    private final String messageRef;
    private final int statusCode;

    /**
     * Creates a send result.
     *
     * @param success whether the sender and message content were accepted
     * @param recipients the per-recipient results, in the order the recipients were attempted
     * @param message the final reply or status text
     */
    public SendResult(boolean success, List<RecipientResult> recipients, String message) {
        this(success, recipients, message, extractMessageRef(message), extractStatusCode(message));
    }

    /**
     * Creates a send result with an explicit message reference parsed from the
     * server response.
     *
     * @param success whether the sender and message content were accepted
     * @param recipients the per-recipient results, in the order the recipients were attempted
     * @param message the final reply or status text
     * @param messageRef the Corbie message reference, or {@code null} when absent
     */
    public SendResult(boolean success, List<RecipientResult> recipients, String message,
                      String messageRef) {
        this(success, recipients, message, messageRef, extractStatusCode(message));
    }

    /**
     * Creates a send result with an explicit message reference and status code.
     *
     * @param success whether the sender and message content were accepted
     * @param recipients the per-recipient results, in the order the recipients were attempted
     * @param message the final reply or status text
     * @param messageRef the Corbie message reference, or {@code null} when absent
     * @param statusCode the SMTP reply code or HTTP status code, or {@code 0} when unknown
     */
    public SendResult(boolean success, List<RecipientResult> recipients, String message,
                      String messageRef, int statusCode) {
        this.success = success;
        this.recipients = recipients == null ? List.of() : List.copyOf(recipients);
        this.message = message;
        this.messageRef = messageRef == null ? extractMessageRef(message) : messageRef;
        this.statusCode = statusCode;
    }

    /**
     * Whether the message was accepted.
     *
     * @return {@code true} when the sender and message content were accepted
     */
    public boolean success() {
        return success;
    }

    /**
     * The per-recipient results, in the order the recipients were attempted.
     * HTTPS submission does not return per-recipient detail.
     *
     * @return the recipient results
     */
    public List<RecipientResult> recipients() {
        return recipients;
    }

    /**
     * The final server reply text, or the HTTP status line for HTTPS
     * submission. Intended for humans and not stable.
     *
     * @return the reply or status text
     */
    public String message() {
        return message;
    }

    /**
     * The Corbie message reference from the final SMTP reply or the HTTPS
     * submission response.
     *
     * @return the reference value, or {@code null} when absent
     */
    public String messageRef() {
        return messageRef;
    }

    /**
     * The SMTP reply code or HTTP status code, or {@code 0} when unavailable.
     *
     * @return the status code
     */
    public int statusCode() {
        return statusCode;
    }

    /**
     * Alias for {@link #statusCode()}.
     *
     * @return the status code
     */
    public int code() {
        return statusCode;
    }

    /**
     * Extracts the server-assigned message reference from a reply, if present
     * (Corbie replies carry it as {@code message_ref=<uuid>}).
     *
     * @param message the reply text, or {@code null}
     * @return the reference value, or {@code null} when absent
     */
    static String extractMessageRef(String message) {
        if (message == null) {
            return null;
        }
        int index = message.indexOf("message_ref=");
        if (index < 0) {
            return null;
        }
        String value = message.substring(index + "message_ref=".length()).trim();
        while (value.startsWith("<")) {
            value = value.substring(1);
        }
        int end = value.length();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '>' || c == ';' || c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                end = i;
                break;
            }
        }
        String reference = value.substring(0, end);
        return reference.isEmpty() ? null : reference;
    }

    private static int extractStatusCode(String message) {
        if (message == null || message.length() < 3) {
            return 0;
        }
        char a = message.charAt(0);
        char b = message.charAt(1);
        char c = message.charAt(2);
        if (a < '1' || a > '5' || b < '0' || b > '9' || c < '0' || c > '9') {
            return 0;
        }
        return (a - '0') * 100 + (b - '0') * 10 + (c - '0');
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SendResult that)) {
            return false;
        }
        return success == that.success
                && statusCode == that.statusCode
                && Objects.equals(recipients, that.recipients)
                && Objects.equals(message, that.message)
                && Objects.equals(messageRef, that.messageRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(success, recipients, message, messageRef, statusCode);
    }

    @Override
    public String toString() {
        return "SendResult[success=" + success + ", recipients=" + recipients
                + ", message=" + message + ", messageRef=" + messageRef
                + ", statusCode=" + statusCode + "]";
    }
}
