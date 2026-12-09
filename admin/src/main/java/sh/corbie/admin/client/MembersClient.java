package sh.corbie.admin.client;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Paged;
import sh.corbie.admin.QueryParams;
import sh.corbie.admin.model.CreateInviteRequest;
import sh.corbie.admin.model.Invite;
import sh.corbie.admin.model.Member;
import sh.corbie.admin.model.MemberRole;
import sh.corbie.admin.model.ReplaceMemberRequest;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Workspace members and invites.
 *
 * <p>Reads require {@code members.read}; writes require {@code members.write}.
 * Only an owner changes an owner, or makes a member an owner.
 */
public final class MembersClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Creates a client bound to the given tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug
     */
    public MembersClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Lists workspace members.
     *
     * @return a lazily paginating collection of members
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<Member> list() throws IOException {
        return list(null);
    }

    Paged<Member> list(QueryParams params) throws IOException {
        return client.paged(base(), params == null ? null : params.toMap(), Member.class);
    }

    /**
     * Replaces a member's role.
     *
     * @param userId the member's user identifier
     * @param role the new role
     * @return the updated member
     * @throws IOException if the request fails or is interrupted
     */
    public Member replaceRole(String userId, MemberRole role) throws IOException {
        return client.put(one(userId), new ReplaceMemberRequest(role)).as(Member.class);
    }

    /**
     * Removes a member from the workspace.
     *
     * <p>The membership is removed, not the user.
     *
     * @param userId the member's user identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void remove(String userId) throws IOException {
        client.delete(one(userId));
    }

    /**
     * Lists workspace invites.
     *
     * @return a lazily paginating collection of invites
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<Invite> listInvites() throws IOException {
        return listInvites(null);
    }

    Paged<Invite> listInvites(QueryParams params) throws IOException {
        return client.paged(invites(), params == null ? null : params.toMap(), Invite.class);
    }

    /**
     * Invites a member.
     *
     * @param request the invited email and role
     * @return the created invite
     * @throws IOException if the request fails or is interrupted
     */
    public Invite createInvite(CreateInviteRequest request) throws IOException {
        return client.post(invites(), request).as(Invite.class);
    }

    /**
     * Invites a member through the given builder consumer.
     *
     * @param configure consumer that configures the request builder
     * @return the created invite
     * @throws IOException if the request fails or is interrupted
     */
    public Invite createInvite(Consumer<CreateInviteRequest.Builder> configure) throws IOException {
        CreateInviteRequest.Builder builder = CreateInviteRequest.builder();
        configure.accept(builder);
        return createInvite(builder.build());
    }

    /**
     * Revokes an invite.
     *
     * @param inviteId the invite identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void revokeInvite(String inviteId) throws IOException {
        client.delete(invites() + "/" + encode(inviteId));
    }

    /**
     * Confirms an invite acceptance that is awaiting member confirmation.
     *
     * @param inviteId the invite identifier
     * @return the new member
     * @throws IOException if the request fails or is interrupted
     */
    public Member confirmInvite(String inviteId) throws IOException {
        return client.post(invites() + "/" + encode(inviteId) + "/confirm", null).as(Member.class);
    }

    private String base() {
        return "/tenants/" + encode(tenantSlug) + "/members";
    }

    private String one(String userId) {
        return base() + "/" + encode(userId);
    }

    private String invites() {
        return "/tenants/" + encode(tenantSlug) + "/invites";
    }

    private static String encode(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8);
    }
}
