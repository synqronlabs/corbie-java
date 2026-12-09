package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A workspace and its lifecycle state.
 *
 * <p>{@code status} is one of {@code active} or {@code closed}. {@code held}
 * reports the scopes the workspace is currently held in.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class Tenant {
    private final String id;
    private final String slug;
    private final TenantStatus status;
    private final String createdAt;
    private final String closedAt;
    private final TenantHeld held;

    /** unique tenant identifier */
    public String id() {
        return id;
    }

    /** URL-friendly tenant slug */
    public String slug() {
        return slug;
    }

    /** tenant lifecycle status */
    public TenantStatus status() {
        return status;
    }

    /** when the tenant was created */
    public String createdAt() {
        return createdAt;
    }

    /** when the tenant was closed, when closed */
    public String closedAt() {
        return closedAt;
    }

    /** the scopes the workspace is held in */
    public TenantHeld held() {
        return held;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Tenant that = (Tenant) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.slug, that.slug)
                && Objects.equals(this.status, that.status)
                && Objects.equals(this.createdAt, that.createdAt)
                && Objects.equals(this.closedAt, that.closedAt)
                && Objects.equals(this.held, that.held);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.slug, this.status, this.createdAt, this.closedAt, this.held);
    }

    @Override
    public String toString() {
        return "Tenant[" + "id=" + this.id + ", " + "slug=" + this.slug + ", " + "status=" + this.status + ", " + "createdAt=" + this.createdAt + ", " + "closedAt=" + this.closedAt + ", " + "held=" + this.held + "]";
    }

    /**
     * Creates a new Tenant.
     *
     * @param id unique tenant identifier
     * @param slug URL-friendly tenant slug
     * @param status tenant lifecycle status
     * @param createdAt when the tenant was created
     * @param closedAt when the tenant was closed, when closed
     * @param held the scopes the workspace is held in
     */
    @JsonCreator
    public Tenant(String id, String slug, TenantStatus status, String createdAt, String closedAt, TenantHeld held) {
        this.id = id;
        this.slug = slug;
        this.status = status;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.held = held;
    }
}
