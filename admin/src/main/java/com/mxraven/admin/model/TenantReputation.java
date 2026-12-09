package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Read-only workspace reputation state.
 *
 * <p>A workspace with no recorded history scores {@code 100}.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class TenantReputation {
    private final String tenantId;
    private final int score;
    private final int consecutiveNegativeCount;
    private final long successfulDeliveryCount;
    private final int successesSinceNegative;
    private final long negativeFeedbackCount;
    private final String lastPositiveAt;
    private final String lastNegativeAt;
    private final String updatedAt;

    /** the workspace identifier */
    public String tenantId() {
        return tenantId;
    }

    /** the reputation score, from {@code 0} to {@code 100} */
    public int score() {
        return score;
    }

    /** consecutive negative signals currently counted */
    public int consecutiveNegativeCount() {
        return consecutiveNegativeCount;
    }

    /** successful deliveries recorded */
    public long successfulDeliveryCount() {
        return successfulDeliveryCount;
    }

    /** successful deliveries since the last negative signal */
    public int successesSinceNegative() {
        return successesSinceNegative;
    }

    /** negative feedback signals recorded */
    public long negativeFeedbackCount() {
        return negativeFeedbackCount;
    }

    /** when the last positive signal arrived, when known */
    public String lastPositiveAt() {
        return lastPositiveAt;
    }

    /** when the last negative signal arrived, when known */
    public String lastNegativeAt() {
        return lastNegativeAt;
    }

    /** when the reputation state was last updated, when known */
    public String updatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TenantReputation that = (TenantReputation) o;
        return Objects.equals(this.tenantId, that.tenantId)
                && this.score == that.score
                && this.consecutiveNegativeCount == that.consecutiveNegativeCount
                && this.successfulDeliveryCount == that.successfulDeliveryCount
                && this.successesSinceNegative == that.successesSinceNegative
                && this.negativeFeedbackCount == that.negativeFeedbackCount
                && Objects.equals(this.lastPositiveAt, that.lastPositiveAt)
                && Objects.equals(this.lastNegativeAt, that.lastNegativeAt)
                && Objects.equals(this.updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.tenantId, this.score, this.consecutiveNegativeCount, this.successfulDeliveryCount, this.successesSinceNegative, this.negativeFeedbackCount, this.lastPositiveAt, this.lastNegativeAt, this.updatedAt);
    }

    @Override
    public String toString() {
        return "TenantReputation[" + "tenantId=" + this.tenantId + ", " + "score=" + this.score + ", " + "consecutiveNegativeCount=" + this.consecutiveNegativeCount + ", " + "successfulDeliveryCount=" + this.successfulDeliveryCount + ", " + "successesSinceNegative=" + this.successesSinceNegative + ", " + "negativeFeedbackCount=" + this.negativeFeedbackCount + ", " + "lastPositiveAt=" + this.lastPositiveAt + ", " + "lastNegativeAt=" + this.lastNegativeAt + ", " + "updatedAt=" + this.updatedAt + "]";
    }

    /**
     * Creates a new TenantReputation.
     *
     * @param tenantId the workspace identifier
     * @param score the reputation score, from {@code 0} to {@code 100}
     * @param consecutiveNegativeCount consecutive negative signals currently counted
     * @param successfulDeliveryCount successful deliveries recorded
     * @param successesSinceNegative successful deliveries since the last negative signal
     * @param negativeFeedbackCount negative feedback signals recorded
     * @param lastPositiveAt when the last positive signal arrived, when known
     * @param lastNegativeAt when the last negative signal arrived, when known
     * @param updatedAt when the reputation state was last updated, when known
     */
    @JsonCreator
    public TenantReputation(String tenantId, int score, int consecutiveNegativeCount, long successfulDeliveryCount, int successesSinceNegative, long negativeFeedbackCount, String lastPositiveAt, String lastNegativeAt, String updatedAt) {
        this.tenantId = tenantId;
        this.score = score;
        this.consecutiveNegativeCount = consecutiveNegativeCount;
        this.successfulDeliveryCount = successfulDeliveryCount;
        this.successesSinceNegative = successesSinceNegative;
        this.negativeFeedbackCount = negativeFeedbackCount;
        this.lastPositiveAt = lastPositiveAt;
        this.lastNegativeAt = lastNegativeAt;
        this.updatedAt = updatedAt;
    }
}
