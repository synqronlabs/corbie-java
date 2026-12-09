package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * An API token returned by creation, including its one-time bearer value.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class IssuedAPIToken {
    private final String token;
    private final APIToken apiToken;

    /** the one-time bearer value */
    public String token() {
        return token;
    }

    /** the token metadata */
    public APIToken apiToken() {
        return apiToken;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        IssuedAPIToken that = (IssuedAPIToken) o;
        return Objects.equals(this.token, that.token)
                && Objects.equals(this.apiToken, that.apiToken);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.token, this.apiToken);
    }

    @Override
    public String toString() {
        return "IssuedAPIToken[" + "token=" + this.token + ", " + "apiToken=" + this.apiToken + "]";
    }

    /**
     * Creates a new IssuedAPIToken.
     *
     * @param token the one-time bearer value
     * @param apiToken the token metadata
     */
    @JsonCreator
    public IssuedAPIToken(String token, APIToken apiToken) {
        this.token = token;
        this.apiToken = apiToken;
    }
}
