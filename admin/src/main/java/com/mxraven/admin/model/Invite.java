package com.mxraven.admin.model;

/**
 * A workspace invite.
 *
 * @param id the invite identifier
 * @param email the invited address
 * @param role the role the invite grants
 * @param status the invite's lifecycle state
 * @param expiresAt when the invite expires
 * @param createdAt when the invite was created
 * @param acceptedBy the accepting user identifier, when accepted
 */
public record Invite(
        String id,
        String email,
        MemberRole role,
        InviteStatus status,
        String expiresAt,
        String createdAt,
        String acceptedBy) {
}
