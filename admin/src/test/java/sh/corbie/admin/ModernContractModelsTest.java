package sh.corbie.admin;

import sh.corbie.admin.model.AutoReplyTemplateContent;
import sh.corbie.admin.model.ConnectedAppInstallation;
import sh.corbie.admin.model.ConnectedAppInstallationStatus;
import sh.corbie.admin.model.EffectiveTenantQuotas;
import sh.corbie.admin.model.InboundRoutingOutcome;
import sh.corbie.admin.model.InboundRoutingOutcomeDisposition;
import sh.corbie.admin.model.ListenerData;
import sh.corbie.admin.model.MailAnalyticsMetrics;
import sh.corbie.admin.model.ListenerType;
import sh.corbie.admin.model.Tenant;
import sh.corbie.admin.model.TenantDedicatedIPPool;
import sh.corbie.admin.model.TenantQuotaUsage;
import sh.corbie.admin.model.TenantStatus;
import sh.corbie.admin.model.SimulationFixture;
import sh.corbie.admin.model.TenantSuppressionData;
import sh.corbie.admin.model.WebhookEndpointData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModernContractModelsTest {
    private final AdminClient client = new AdminClient("http://localhost:1", "token");

    @Test
    void mapsTheListenerScriptFieldsAndDropsTheDefaultAction() throws Exception {
        ListenerData listener = client.json().readValue("""
                {"id":"l1","tenant_id":"t1","display_name":"Inbound","listener_type":"mta",
                 "stream_type":"transactional","rspamd_scanning_enabled":true,
                 "active_script_revision_id":"rev-1","script_body_access":true}""",
                ListenerData.class);

        assertEquals(ListenerType.MTA, listener.listenerType());
        assertEquals("rev-1", listener.activeScriptRevisionId());
        assertTrue(listener.scriptBodyAccess());
    }

    @Test
    void mapsTheSuppressionCanonicalIdentityAndFeedbackFields() throws Exception {
        TenantSuppressionData suppression = client.json().readValue("""
                {"tenant_id":"t1","email_address":"User+tag@example.com",
                 "canonical_email_address":"user@example.com","reason":"bounce",
                 "system_managed":true,"source":"one_click_unsubscribe","feedback_count":4,
                 "added_at":"2026-01-01T00:00:00Z","last_feedback_at":"2026-01-02T00:00:00Z",
                 "updated_at":"2026-01-02T00:00:00Z"}""",
                TenantSuppressionData.class);

        assertEquals("user@example.com", suppression.canonicalEmailAddress());
        assertTrue(suppression.systemManaged());
        assertEquals("one_click_unsubscribe", suppression.source());
        assertEquals(4, suppression.feedbackCount());
    }

    @Test
    void mapsTheRenamedRoutingAndEndpointQuotas() throws Exception {
        EffectiveTenantQuotas effective = client.json().readValue("""
                {"profile_id":"p1","profile_ref":"default","profile_display_name":"Default",
                 "profile_is_active":true,"max_script_source_bytes":131072,
                 "max_script_revisions_per_listener":20,"max_http_endpoints":10}""",
                EffectiveTenantQuotas.class);
        assertEquals(131072, effective.maxScriptSourceBytes());
        assertEquals(20, effective.maxScriptRevisionsPerListener());
        assertEquals(10, effective.maxHttpEndpoints());

        TenantQuotaUsage usage = client.json().readValue("""
                {"submission_listeners":1,"mta_listeners":2,"domains":3,"inbound_routes":4,
                 "listener_credentials":5,"script_source_bytes":4096,"smtp_relays":6,
                 "storage_integrations":7,"http_endpoints":8,"auto_reply_templates":9,
                 "manual_tenant_suppressions":11,"recipient_sets":12,
                 "recipient_set_members":13,"dedicated_ip_leases":14,
                 "dedicated_ip_addresses":15}""",
                TenantQuotaUsage.class);
        assertEquals(4096, usage.scriptSourceBytes());
        assertEquals(8, usage.httpEndpoints());
        assertEquals(5, usage.listenerCredentials());
    }

    @Test
    void mapsTheTenantLifecycleAndHolds() throws Exception {
        Tenant tenant = client.json().readValue("""
                {"id":"t1","slug":"acme","status":"closed","created_at":"2026-01-01T00:00:00Z",
                 "closed_at":"2026-02-01T00:00:00Z",
                 "held":{"access":false,"outbound":true}}""",
                Tenant.class);
        assertEquals(TenantStatus.CLOSED, tenant.status());
        assertEquals("2026-02-01T00:00:00Z", tenant.closedAt());
        assertFalse(tenant.held().access());
        assertTrue(tenant.held().outbound());
    }

    @Test
    void mapsTheConnectedAppInstallationFields() throws Exception {
        ConnectedAppInstallation installation = client.json().readValue("""
                {"id":"i1","app_name":"Risk bot","client_id":"client-1",
                 "scopes":["connected_apps.read"],"status":"active",
                 "approved_at":"2026-01-01T00:00:00Z","last_used_at":null}""",
                ConnectedAppInstallation.class);
        assertEquals("Risk bot", installation.appName());
        assertEquals("client-1", installation.clientId());
        assertEquals("connected_apps.read", installation.scopes().get(0));
        assertEquals(ConnectedAppInstallationStatus.ACTIVE, installation.status());
        assertEquals("2026-01-01T00:00:00Z", installation.approvedAt());
        assertNull(installation.revokedAt());
    }

    @Test
    void mapsTheRevokedConnectedAppInstallationFields() throws Exception {
        ConnectedAppInstallation installation = client.json().readValue("""
                {"id":"i2","app_name":"Legacy","client_id":"client-2",
                 "scopes":[],"status":"revoked",
                 "approved_at":"2025-12-01T00:00:00Z",
                 "revoked_at":"2026-02-01T00:00:00Z","last_used_at":null}""",
                ConnectedAppInstallation.class);
        assertEquals(ConnectedAppInstallationStatus.REVOKED, installation.status());
        assertEquals("2026-02-01T00:00:00Z", installation.revokedAt());
    }

    @Test
    void mapsTheUsageUnitsMetric() throws Exception {
        MailAnalyticsMetrics metrics = client.json().readValue("""
                {"accepted_messages":{"total":1,"submission":1,"mta":0},
                 "egress_tasks":1,"data_bytes":10,"usage_units":1,
                 "terminal_outcomes":{"succeeded":1,"failed":0,"expired":0,"suppressed":0},
                 "delivery_success_rate":{"numerator":1,"denominator":1,"value":1.0},
                 "smtp_responses":{"successful":1,"temporary_failure":0,"permanent_failure":0},
                 "feedback":{"dsn":0,"arf":0,"one_click_unsubscribe":0,"tenant_training":0},
                 "suppressions_applied":0}""",
                MailAnalyticsMetrics.class);
        assertEquals(1, metrics.usageUnits());
    }

    @Test
    void mapsTheSimulationContentFields() throws Exception {
        SimulationFixture fixture = client.json().readValue("""
                {"mail_from":"sender@example.com","body_text":"plain","body_html":"<a href=\\\"https://x\\\">x</a>",
                 "attachments":[{"filename":"a.pdf","content_type":"application/pdf",
                                 "size_bytes":12,"inline":false}]}""",
                SimulationFixture.class);
        assertEquals("<a href=\"https://x\">x</a>", fixture.bodyHtml());
        assertEquals(1, fixture.attachments().size());
        assertEquals("a.pdf", fixture.attachments().get(0).filename());
        assertEquals(12L, fixture.attachments().get(0).sizeBytes());
    }

    @Test
    void mapsTheWebhookCredentialHeader() throws Exception {
        WebhookEndpointData endpoint = client.json().readValue("""
                {"id":"e1","tenant_id":"t1","webhook_ref":"risk","display_name":"Risk",
                 "target_url":"https://risk.example/check","signing_kid":"whk_1",
                 "has_signing_secret":true,"credential_header":"X-API-Key","is_active":true,
                 "created_at":"2026-01-01T00:00:00Z","updated_at":"2026-01-01T00:00:00Z"}""",
                WebhookEndpointData.class);
        assertEquals("X-API-Key", endpoint.credentialHeader());
    }

    @Test
    void mapsTheDedicatedPoolLeaseReference() throws Exception {
        TenantDedicatedIPPool pool = client.json().readValue("""
                {"id":"pool-1","name":"Warp","stream_type":"transactional","ref":"lease-1"}""",
                TenantDedicatedIPPool.class);
        assertEquals("lease-1", pool.ref());
    }

    @Test
    void mapsTheInboundRoutingOutcomeRevision() throws Exception {
        InboundRoutingOutcome outcome = client.json().readValue("""
                {"id":"o1","listener_id":"l1","message_ref":"m1","recipient_ordinal":0,
                 "recipient_domain":"example.com","script_revision_id":"rev-1",
                 "used_listener_default":false,"terminal_action":"REJECT",
                 "disposition":"smtp_rejected","smtp_status_code":550,
                 "enhanced_status_code":"5.7.1","audit_reason":"dmarc",
                 "created_at":"2026-01-01T00:00:00Z"}""",
                InboundRoutingOutcome.class);
        assertEquals("rev-1", outcome.scriptRevisionId());
        assertEquals(InboundRoutingOutcomeDisposition.SMTP_REJECTED, outcome.disposition());
        assertFalse(outcome.usedListenerDefault());
    }

    @Test
    void mapsTheStoredAutoReplyContent() throws Exception {
        AutoReplyTemplateContent content = client.json().readValue("""
                {"subject":"We are away","text_body":"back soon","html_body":"<p>back soon</p>",
                 "headers":[{"name":"X-Away","value":"1"}]}""",
                AutoReplyTemplateContent.class);
        assertEquals("We are away", content.subject());
        assertEquals(1, content.headers().size());
    }
}
