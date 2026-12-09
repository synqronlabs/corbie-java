package com.mxraven.admin.model;

/**
 * A workspace member.
 *
 * @param userId the member's user identifier
 * @param displayName the member's display name
 * @param email the member's email address, when known
 * @param role the member's role
 * @param joinedAt when the member joined
 */
public record Member(
        String userId,
        String displayName,
        String email,
        MemberRole role,
        String joinedAt) {
}
