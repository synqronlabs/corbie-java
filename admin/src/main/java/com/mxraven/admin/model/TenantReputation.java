package com.mxraven.admin.model;

/**
 * Read-only workspace reputation state.
 *
 * <p>A workspace with no recorded history scores {@code 100}.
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
public record TenantReputation(
        String tenantId,
        int score,
        int consecutiveNegativeCount,
        long successfulDeliveryCount,
        int successesSinceNegative,
        long negativeFeedbackCount,
        String lastPositiveAt,
        String lastNegativeAt,
        String updatedAt) {
}
