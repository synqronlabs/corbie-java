package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Role held by a workspace member. */
public enum MemberRole {
    /** Manages members and closes the workspace. */
    OWNER("owner"),
    /** Holds every permission except owner-only operations. */
    ADMIN("admin"),
    /** Configures mail. */
    OPERATOR("operator");

    private final String wire;

    MemberRole(String wire) {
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
    public static MemberRole fromWire(String value) {
        if (value == null) {
            return null;
        }
        for (MemberRole candidate : values()) {
            if (candidate.wire.equals(value)) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("unknown MemberRole value: " + value);
    }
}
