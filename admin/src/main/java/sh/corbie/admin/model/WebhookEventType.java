package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Notification event type delivered by a listener webhook subscription. */
public enum WebhookEventType {
    /** Every event type, including types added later. Must be the only selection. */
    ALL("*"),
    /** A message the listener accepted. */
    ACCEPTED("accepted"),
    /** One delivery attempt for an accepted message. */
    ATTEMPT("attempt"),
    /** A sampled routing-script fault. */
    FAULT("fault");

    private final String wire;

    WebhookEventType(String wire) {
        this.wire = wire;
    }

    /**
     * The wire value.
     *
     * @return the wire value
     */
    @JsonValue
    public String wire() {
        return wire;
    }

    /**
     * Resolves the event type from its wire value.
     *
     * @param value wire value, or {@code null}
     * @return the matching constant, or {@code null} when {@code value} is {@code null}
     * @throws IllegalArgumentException when the value is unknown
     */
    @JsonCreator
    public static WebhookEventType fromWire(String value) {
        if (value == null) {
            return null;
        }
        for (WebhookEventType candidate : values()) {
            if (candidate.wire.equals(value)) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("unknown WebhookEventType value: " + value);
    }
}
