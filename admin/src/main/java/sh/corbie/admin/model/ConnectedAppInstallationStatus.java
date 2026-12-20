package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Lifecycle state of a connected-app installation.
 */
public enum ConnectedAppInstallationStatus {
    /**
     * Holds access to the workspace.
     */
    ACTIVE("active"),
    /**
     * Lost access by a member revoking it or by a reused refresh token, and
     * stays listed as history.
     */
    REVOKED("revoked");

    private final String wire;

    ConnectedAppInstallationStatus(String wire) {
        this.wire = wire;
    }

    /**
     * The {@code snake_case} value used on the wire.
     *
     * @return the {@code snake_case} value used on the wire
     */
    @JsonValue
    public String wire() {
        return wire;
    }

    /**
     * Resolves the installation status from its wire value.
     *
     * @param value wire value, or {@code null}
     * @return the matching constant, or {@code null} when {@code value} is {@code null}
     * @throws IllegalArgumentException if the value is unknown
     */
    @JsonCreator
    public static ConnectedAppInstallationStatus fromWire(String value) {
        if (value == null) {
            return null;
        }
        for (ConnectedAppInstallationStatus candidate : values()) {
            if (candidate.wire.equals(value)) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("unknown ConnectedAppInstallationStatus value: " + value);
    }
}
