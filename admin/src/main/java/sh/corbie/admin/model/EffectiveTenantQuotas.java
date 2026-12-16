package sh.corbie.admin.model;

/**
 * Effective tenant quota values after merging the guardrail profile with any
 * tenant overrides, plus the profile they were derived from.
 *
 * @param profileId guardrail profile identifier the quotas were derived from
 * @param profileRef guardrail profile reference
 * @param profileDisplayName guardrail profile display name
 * @param profileIsActive whether the guardrail profile is active
 * @param maxSubmissionListeners maximum submission listeners allowed
 * @param maxMtaListeners maximum MTA listeners allowed
 * @param maxDomains maximum domains allowed
 * @param maxInboundRoutes maximum inbound routes allowed
 * @param maxListenerCredentials maximum listener credentials allowed
 * @param maxListenerCredentialsPerListener maximum listener credentials per listener
 * @param maxScriptSourceBytes maximum total routing-script source bytes allowed
 * @param maxScriptRevisionsPerListener maximum retained routing-script revisions per listener
 * @param maxWebhookSubscriptionsPerListener maximum webhook subscriptions per listener
 * @param maxSmtpRelays maximum SMTP relays allowed
 * @param maxStorageIntegrations maximum storage integrations allowed
 * @param maxHttpEndpoints maximum HTTP endpoints allowed
 * @param maxAutoReplyTemplates maximum auto-reply templates allowed
 * @param maxManualTenantSuppressions maximum manual tenant suppressions allowed
 * @param maxRecipientSets maximum recipient sets allowed
 * @param maxRecipientSetMembers maximum recipient-set members allowed
 * @param maxRecipientSetMembersPerSet maximum recipient-set members per set
 * @param maxDedicatedIpLeases maximum dedicated IP leases allowed
 * @param maxDedicatedIpAddresses maximum dedicated IP addresses allowed
 * @param submissionBaseRecipientRatePerMinute base submission recipient rate per minute
 * @param submissionBurst submission burst allowance
 * @param submissionMaxConcurrency maximum concurrent submission tasks
 * @param submissionMinRateMultiplier minimum submission rate multiplier
 * @param mtaMessageRatePerMinute MTA message rate per minute
 * @param mtaRecipientRatePerMinute MTA recipient rate per minute
 * @param mtaTaskRatePerMinute MTA task rate per minute
 * @param mtaBurst MTA burst allowance
 * @param mtaMaxConcurrency maximum concurrent MTA tasks
 * @param mtaRspamdScanningEnabled whether Rspamd scanning is enabled for MTA listeners
 * @param reputationRecoveryTargetScore target reputation score for recovery
 * @param reputationSpamComplaintWeight reputation weight applied to spam complaints
 * @param reputationPolicyViolationWeight reputation weight applied to policy violations
 * @param reputationHardBounceWeight reputation weight applied to hard bounces
 * @param reputationUnsubscribeWeight reputation weight applied to unsubscribes
 * @param reputationNegativeStreakBonusCap cap on the negative-streak bonus
 * @param reputationUnsubscribeWindowSeconds unsubscribe window in seconds
 * @param reputationUnsubscribeThreshold unsubscribe count threshold
 * @param reputationRecoveryQuietPeriodSeconds quiet period before recovery in seconds
 * @param reputationRecoverySuccessesPerPoint successful sends required per recovery point
 */
public record EffectiveTenantQuotas(
        String profileId,
        String profileRef,
        String profileDisplayName,
        boolean profileIsActive,
        Integer maxSubmissionListeners,
        Integer maxMtaListeners,
        Integer maxDomains,
        Integer maxInboundRoutes,
        Integer maxListenerCredentials,
        Integer maxListenerCredentialsPerListener,
        Integer maxScriptSourceBytes,
        Integer maxScriptRevisionsPerListener,
        Integer maxWebhookSubscriptionsPerListener,
        Integer maxSmtpRelays,
        Integer maxStorageIntegrations,
        Integer maxHttpEndpoints,
        Integer maxAutoReplyTemplates,
        Integer maxManualTenantSuppressions,
        Integer maxRecipientSets,
        Integer maxRecipientSetMembers,
        Integer maxRecipientSetMembersPerSet,
        Integer maxDedicatedIpLeases,
        Integer maxDedicatedIpAddresses,
        Double submissionBaseRecipientRatePerMinute,
        Integer submissionBurst,
        Integer submissionMaxConcurrency,
        Double submissionMinRateMultiplier,
        Double mtaMessageRatePerMinute,
        Double mtaRecipientRatePerMinute,
        Double mtaTaskRatePerMinute,
        Integer mtaBurst,
        Integer mtaMaxConcurrency,
        Boolean mtaRspamdScanningEnabled,
        Integer reputationRecoveryTargetScore,
        Integer reputationSpamComplaintWeight,
        Integer reputationPolicyViolationWeight,
        Integer reputationHardBounceWeight,
        Integer reputationUnsubscribeWeight,
        Integer reputationNegativeStreakBonusCap,
        Long reputationUnsubscribeWindowSeconds,
        Long reputationUnsubscribeThreshold,
        Long reputationRecoveryQuietPeriodSeconds,
        Long reputationRecoverySuccessesPerPoint) {
}
