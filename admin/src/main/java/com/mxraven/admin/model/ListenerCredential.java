package com.mxraven.admin.model;

import com.mxraven.admin.AdminClient;
import com.mxraven.admin.Entity;

/**
 * A listener credential without secret material.
 *
 * <p>A submission listener's credential authenticates SMTP submission; an MTA
 * listener's credential authenticates the client notification channel. The
 * plaintext secret is only ever returned by the create operation as
 * {@link IssuedListenerCredential}. There is no per-credential read; only
 * deletion.
 */
public final class ListenerCredential extends Entity<ListenerCredentialData> {
    /**
     * Creates a credential entity bound to a client, path, and backing data.
     *
     * @param client admin client used for requests
     * @param path resource path
     * @param data backing credential data
     */
    public ListenerCredential(AdminClient client, String path, ListenerCredentialData data) {
        super(client, path, data);
    }

    /**
     * Returns the credential identifier.
     *
     * @return the credential identifier
     */
    public String id() {
        return data.id();
    }

    /**
     * Returns the owning tenant identifier.
     *
     * @return the owning tenant identifier
     */
    public String tenantId() {
        return data.tenantId();
    }

    /**
     * Returns the listener the credential is scoped to.
     *
     * @return the listener identifier
     */
    public String listenerId() {
        return data.listenerId();
    }

    /**
     * Returns the credential username.
     *
     * @return the credential username
     */
    public String username() {
        return data.username();
    }
}
