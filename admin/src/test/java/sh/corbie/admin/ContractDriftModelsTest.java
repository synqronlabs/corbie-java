package sh.corbie.admin;

import org.junit.jupiter.api.Test;
import sh.corbie.admin.model.DomainData;
import sh.corbie.admin.model.EffectiveTenantQuotas;
import sh.corbie.admin.model.ListenerScopedQuotaUsage;
import sh.corbie.admin.model.MaskedCredential;
import sh.corbie.admin.model.RecipientSetScopedQuotaUsage;
import sh.corbie.admin.model.StorageIntegrationData;
import sh.corbie.admin.model.TenantQuotaUsage;
import sh.corbie.admin.model.WebhookEventType;
import sh.corbie.admin.model.WebhookSubscriptionData;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContractDriftModelsTest {
    private final AdminClient client = new AdminClient("http://localhost:1", "token");

    @Test
    void mapsDkimRotationStateOnDomains() throws Exception {
        DomainData domain = client.json().readValue(
                "{\"id\":\"d1\",\"tenant_id\":\"t1\",\"domain_name\":\"example.com\","
                        + "\"verification_token\":\"tok\",\"sending_enabled\":true,"
                        + "\"dkim_active_selector\":\"crb2\","
                        + "\"dkim_rotated_at\":\"2026-01-01T00:00:00Z\","
                        + "\"dkim_rotation_requested_at\":\"2026-02-01T00:00:00Z\","
                        + "\"spf_verified\":true,\"dkim_verified\":true,"
                        + "\"dmarc_verified\":true,\"dmarc_report_address\":null,"
                        + "\"dns_last_checked_at\":null,\"status\":\"verified\"}",
                DomainData.class);
        assertEquals("crb2", domain.dkimActiveSelector());
        assertEquals("2026-01-01T00:00:00Z", domain.dkimRotatedAt());
        assertEquals("2026-02-01T00:00:00Z", domain.dkimRotationRequestedAt());
    }

    @Test
    void mapsNewQuotaFieldsAndScopedUsage() throws Exception {
        EffectiveTenantQuotas effective = client.json().readValue(
                "{\"profile_id\":\"p1\",\"profile_ref\":\"default\","
                        + "\"profile_display_name\":\"Default\",\"profile_is_active\":true,"
                        + "\"max_webhook_subscriptions_per_listener\":10}",
                EffectiveTenantQuotas.class);
        assertEquals(Integer.valueOf(10), effective.maxWebhookSubscriptionsPerListener());

        TenantQuotaUsage usage = client.json().readValue(
                "{\"submission_listeners\":1,\"mta_listeners\":2,\"domains\":3,"
                        + "\"inbound_routes\":4,\"listener_credentials\":5,"
                        + "\"script_source_bytes\":4096,\"smtp_relays\":6,"
                        + "\"storage_integrations\":7,\"http_endpoints\":8,"
                        + "\"auto_reply_templates\":9,\"manual_tenant_suppressions\":11,"
                        + "\"recipient_sets\":12,\"recipient_set_members\":13,"
                        + "\"dedicated_ip_leases\":14,\"dedicated_ip_addresses\":15,"
                        + "\"listener_credentials_per_listener\":{\"usage\":3,"
                        + "\"listener_id\":\"l1\",\"listener_display_name\":\"Outbound\"},"
                        + "\"script_revisions_per_listener\":{\"usage\":4,"
                        + "\"listener_id\":\"l1\",\"listener_display_name\":\"Outbound\"},"
                        + "\"webhook_subscriptions_per_listener\":{\"usage\":2,"
                        + "\"listener_id\":\"l2\",\"listener_display_name\":\"Inbound\"},"
                        + "\"recipient_set_members_per_set\":{\"usage\":6,"
                        + "\"recipient_set_id\":\"s1\",\"set_ref\":\"vip\","
                        + "\"display_name\":\"VIP\"}}",
                TenantQuotaUsage.class);
        ListenerScopedQuotaUsage credentials = usage.listenerCredentialsPerListener();
        assertEquals(3, credentials.usage());
        assertEquals("l1", credentials.listenerId());
        assertEquals(4, usage.scriptRevisionsPerListener().usage());
        assertEquals(2, usage.webhookSubscriptionsPerListener().usage());
        RecipientSetScopedQuotaUsage set = usage.recipientSetMembersPerSet();
        assertEquals(6, set.usage());
        assertEquals("s1", set.recipientSetId());
        assertEquals("vip", set.setRef());
        assertEquals("VIP", set.displayName());
    }

    @Test
    void mapsReadIntegrationConfigurationAndMaskedSecrets() throws Exception {
        StorageIntegrationData integration = client.json().readValue(
                "{\"id\":\"s1\",\"tenant_id\":\"t1\",\"storage_ref\":\"archive\","
                        + "\"display_name\":\"Archive\",\"is_active\":true,"
                        + "\"credentials_present\":true,\"bucket_name\":\"bucket\","
                        + "\"region\":\"us-east-1\",\"endpoint_url\":\"\","
                        + "\"force_path_style\":false,\"access_key\":\"access\","
                        + "\"secret_key\":{\"present\":true,\"length\":24}}",
                StorageIntegrationData.class);
        assertEquals("bucket", integration.bucketName());
        assertEquals("us-east-1", integration.region());
        assertEquals("", integration.endpointUrl());
        assertEquals(Boolean.FALSE, integration.forcePathStyle());
        assertEquals("access", integration.accessKey());
        assertEquals(new MaskedCredential(true, 24), integration.secretKey());

        StorageIntegrationData omitted = client.json().readValue(
                "{\"id\":\"s1\",\"tenant_id\":\"t1\",\"storage_ref\":\"archive\","
                        + "\"display_name\":\"Archive\",\"is_active\":true,"
                        + "\"credentials_present\":false}",
                StorageIntegrationData.class);
        assertNull(omitted.bucketName());
        assertNull(omitted.secretKey());
    }

    @Test
    void mapsWebhookSubscriptionsAndValidatesEventTypes() throws Exception {
        WebhookSubscriptionData subscription = client.json().readValue(
                "{\"id\":\"s1\",\"tenant_id\":\"t1\",\"listener_id\":\"l1\","
                        + "\"webhook_endpoint_id\":\"e1\","
                        + "\"event_types\":[\"accepted\",\"fault\"],"
                        + "\"created_at\":\"2026-01-01T00:00:00Z\"}",
                WebhookSubscriptionData.class);
        assertEquals(Arrays.asList(WebhookEventType.ACCEPTED, WebhookEventType.FAULT),
                subscription.eventTypes());
        assertThrows(IllegalArgumentException.class,
                () -> new WebhookSubscriptionData("s1", "t1", "l1", "e1",
                        Arrays.asList(WebhookEventType.ALL, WebhookEventType.ATTEMPT), "now"));
    }
}
