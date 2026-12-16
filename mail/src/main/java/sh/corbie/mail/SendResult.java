package sh.corbie.mail;

import sh.corbie.mail.internal.Java8;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

import java.util.List;

/**
 * The outcome of a mail submission, over SMTP or HTTPS.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class SendResult {
    private final boolean success;
    private final List<RecipientResult> recipients;
    private final String message;
    private final String messageRef;
    private final int statusCode;

    /** whether the message was accepted */
    public boolean success() {
        return success;
    }

    /** the per-recipient results, in the order the recipients were attempted */
    public List<RecipientResult> recipients() {
        return recipients;
    }

    /** the final server reply text, or the HTTPS status line */
    public String message() {
        return message;
    }

    /** the Corbie message reference, or {@code null} when absent */
    public String messageRef() {
        return messageRef;
    }

    /** the SMTP reply code or HTTP status code, or {@code 0} when unavailable */
    public int statusCode() {
        return statusCode;
    }

    /** alias for {@link #statusCode()} */
    public int code() {
        return statusCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SendResult that = (SendResult) o;
        return this.success == that.success
                && this.statusCode == that.statusCode
                && Objects.equals(this.recipients, that.recipients)
                && Objects.equals(this.message, that.message)
                && Objects.equals(this.messageRef, that.messageRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.success, this.recipients, this.message, this.messageRef,
                this.statusCode);
    }

    @Override
    public String toString() {
        return "SendResult[success=" + this.success + ", recipients=" + this.recipients
                + ", message=" + this.message + ", messageRef=" + this.messageRef
                + ", statusCode=" + this.statusCode + "]";
    }

    /**
     * Creates a send result.
     *
     * @param success whether the sender and message content were accepted
     * @param recipients the per-recipient results, in the order the recipients were attempted
     * @param message the final reply or status text
     */
    @JsonCreator
    public SendResult(boolean success, List<RecipientResult> recipients, String message) {
        this(success, recipients, message, extractMessageRef(message), extractStatusCode(message));
    }

    /**
     * Creates a send result with an explicit message reference.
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
     * @param statusCode the SMTP reply code or HTTP status code
     */
    public SendResult(boolean success, List<RecipientResult> recipients, String message,
                      String messageRef, int statusCode) {
        recipients = recipients == null ? Java8.<RecipientResult>list() : Java8.copyList(recipients);
        this.success = success;
        this.recipients = recipients;
        this.message = message;
        this.messageRef = messageRef == null ? extractMessageRef(message) : messageRef;
        this.statusCode = statusCode;
    }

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
}
