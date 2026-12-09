package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Lifecycle state of a workspace invite. */
public enum InviteStatus {
    /** Waiting for the invitee. */
    PENDING("pending"),
    /** Accepted by a person whose provider did not report a verified email, waiting for confirmation. */
    AWAITING_CONFIRMATION("awaiting_confirmation"),
    /** Accepted. */
    ACCEPTED("accepted"),
    /** Revoked. */
    REVOKED("revoked"),
    /** Expired. */
    EXPIRED("expired");

    private final String wire;

    InviteStatus(String wire) {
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
     * Resolves the constant for a wire value.
     *
     * @param value wire value, or {@code null}
     * @return the matching constant, or {@code null} when {@code value} is {@code null}
     * @throws IllegalArgumentException if the value is unknown
     */
    @JsonCreator
    public static InviteStatus fromWire(String value) {
        if (value == null) {
            return null;
        }
        for (InviteStatus candidate : values()) {
            if (candidate.wire.equals(value)) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("unknown InviteStatus value: " + value);
    }
}
