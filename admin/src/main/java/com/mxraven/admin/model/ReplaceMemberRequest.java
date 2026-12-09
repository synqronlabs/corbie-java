package com.mxraven.admin.model;

/**
 * Request body for {@code PUT /v1/tenants/{slug}/members/{user_id}}.
 *
 * @param role the member's new role
 */
public record ReplaceMemberRequest(MemberRole role) {

    /**
     * Validates and creates the request.
     *
     * @param role the member's new role
     * @throws IllegalArgumentException if the role is missing
     */
    public ReplaceMemberRequest {
        RequestSupport.require(role, "role");
    }
}
