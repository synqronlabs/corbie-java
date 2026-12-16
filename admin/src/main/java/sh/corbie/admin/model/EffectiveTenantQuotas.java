package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Effective tenant quota values after merging the guardrail profile with any
 * tenant overrides, plus the profile they were derived from.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class EffectiveTenantQuotas {
    private final String profileId;
    private final String profileRef;
    private final String profileDisplayName;
    private final boolean profileIsActive;
    private final Integer maxSubmissionListeners;
    private final Integer maxMtaListeners;
    private final Integer maxDomains;
    private final Integer maxInboundRoutes;
    private final Integer maxListenerCredentials;
    private final Integer maxListenerCredentialsPerListener;
    private final Integer maxScriptSourceBytes;
    private final Integer maxScriptRevisionsPerListener;
    private final Integer maxWebhookSubscriptionsPerListener;
    private final Integer maxSmtpRelays;
    private final Integer maxStorageIntegrations;
    private final Integer maxHttpEndpoints;
    private final Integer maxAutoReplyTemplates;
    private final Integer maxManualTenantSuppressions;
    private final Integer maxRecipientSets;
    private final Integer maxRecipientSetMembers;
    private final Integer maxRecipientSetMembersPerSet;
    private final Integer maxDedicatedIpLeases;
    private final Integer maxDedicatedIpAddresses;
    private final Double submissionBaseRecipientRatePerMinute;
    private final Integer submissionBurst;
    private final Integer submissionMaxConcurrency;
    private final Double submissionMinRateMultiplier;
    private final Double mtaMessageRatePerMinute;
    private final Double mtaRecipientRatePerMinute;
    private final Double mtaTaskRatePerMinute;
    private final Integer mtaBurst;
    private final Integer mtaMaxConcurrency;
    private final Boolean mtaRspamdScanningEnabled;
    private final Integer reputationRecoveryTargetScore;
    private final Integer reputationSpamComplaintWeight;
    private final Integer reputationPolicyViolationWeight;
    private final Integer reputationHardBounceWeight;
    private final Integer reputationUnsubscribeWeight;
    private final Integer reputationNegativeStreakBonusCap;
    private final Long reputationUnsubscribeWindowSeconds;
    private final Long reputationUnsubscribeThreshold;
    private final Long reputationRecoveryQuietPeriodSeconds;
    private final Long reputationRecoverySuccessesPerPoint;

    /** guardrail profile identifier the quotas were derived from */
    public String profileId() {
        return profileId;
    }

    /** guardrail profile reference */
    public String profileRef() {
        return profileRef;
    }

    /** guardrail profile display name */
    public String profileDisplayName() {
        return profileDisplayName;
    }

    /** whether the guardrail profile is active */
    public boolean profileIsActive() {
        return profileIsActive;
    }

    /** maximum submission listeners allowed */
    public Integer maxSubmissionListeners() {
        return maxSubmissionListeners;
    }

    /** maximum MTA listeners allowed */
    public Integer maxMtaListeners() {
        return maxMtaListeners;
    }

    /** maximum domains allowed */
    public Integer maxDomains() {
        return maxDomains;
    }

    /** maximum inbound routes allowed */
    public Integer maxInboundRoutes() {
        return maxInboundRoutes;
    }

    /** maximum listener credentials allowed */
    public Integer maxListenerCredentials() {
        return maxListenerCredentials;
    }

    /** maximum listener credentials per listener */
    public Integer maxListenerCredentialsPerListener() {
        return maxListenerCredentialsPerListener;
    }

    /** maximum total routing-script source bytes allowed */
    public Integer maxScriptSourceBytes() {
        return maxScriptSourceBytes;
    }

    /** maximum retained routing-script revisions per listener */
    public Integer maxScriptRevisionsPerListener() {
        return maxScriptRevisionsPerListener;
    }

    /** maximum webhook subscriptions per listener */
    public Integer maxWebhookSubscriptionsPerListener() {
        return maxWebhookSubscriptionsPerListener;
    }

    /** maximum SMTP relays allowed */
    public Integer maxSmtpRelays() {
        return maxSmtpRelays;
    }

    /** maximum storage integrations allowed */
    public Integer maxStorageIntegrations() {
        return maxStorageIntegrations;
    }

    /** maximum HTTP endpoints allowed */
    public Integer maxHttpEndpoints() {
        return maxHttpEndpoints;
    }

    /** maximum auto-reply templates allowed */
    public Integer maxAutoReplyTemplates() {
        return maxAutoReplyTemplates;
    }

    /** maximum manual tenant suppressions allowed */
    public Integer maxManualTenantSuppressions() {
        return maxManualTenantSuppressions;
    }

    /** maximum recipient sets allowed */
    public Integer maxRecipientSets() {
        return maxRecipientSets;
    }

    /** maximum recipient-set members allowed */
    public Integer maxRecipientSetMembers() {
        return maxRecipientSetMembers;
    }

    /** maximum recipient-set members per set */
    public Integer maxRecipientSetMembersPerSet() {
        return maxRecipientSetMembersPerSet;
    }

    /** maximum dedicated IP leases allowed */
    public Integer maxDedicatedIpLeases() {
        return maxDedicatedIpLeases;
    }

    /** maximum dedicated IP addresses allowed */
    public Integer maxDedicatedIpAddresses() {
        return maxDedicatedIpAddresses;
    }

    /** base submission recipient rate per minute */
    public Double submissionBaseRecipientRatePerMinute() {
        return submissionBaseRecipientRatePerMinute;
    }

    /** submission burst allowance */
    public Integer submissionBurst() {
        return submissionBurst;
    }

    /** maximum concurrent submission tasks */
    public Integer submissionMaxConcurrency() {
        return submissionMaxConcurrency;
    }

    /** minimum submission rate multiplier */
    public Double submissionMinRateMultiplier() {
        return submissionMinRateMultiplier;
    }

    /** MTA message rate per minute */
    public Double mtaMessageRatePerMinute() {
        return mtaMessageRatePerMinute;
    }

    /** MTA recipient rate per minute */
    public Double mtaRecipientRatePerMinute() {
        return mtaRecipientRatePerMinute;
    }

    /** MTA task rate per minute */
    public Double mtaTaskRatePerMinute() {
        return mtaTaskRatePerMinute;
    }

    /** MTA burst allowance */
    public Integer mtaBurst() {
        return mtaBurst;
    }

    /** maximum concurrent MTA tasks */
    public Integer mtaMaxConcurrency() {
        return mtaMaxConcurrency;
    }

    /** whether Rspamd scanning is enabled for MTA listeners */
    public Boolean mtaRspamdScanningEnabled() {
        return mtaRspamdScanningEnabled;
    }

    /** target reputation score for recovery */
    public Integer reputationRecoveryTargetScore() {
        return reputationRecoveryTargetScore;
    }

    /** reputation weight applied to spam complaints */
    public Integer reputationSpamComplaintWeight() {
        return reputationSpamComplaintWeight;
    }

    /** reputation weight applied to policy violations */
    public Integer reputationPolicyViolationWeight() {
        return reputationPolicyViolationWeight;
    }

    /** reputation weight applied to hard bounces */
    public Integer reputationHardBounceWeight() {
        return reputationHardBounceWeight;
    }

    /** reputation weight applied to unsubscribes */
    public Integer reputationUnsubscribeWeight() {
        return reputationUnsubscribeWeight;
    }

    /** cap on the negative-streak bonus */
    public Integer reputationNegativeStreakBonusCap() {
        return reputationNegativeStreakBonusCap;
    }

    /** unsubscribe window in seconds */
    public Long reputationUnsubscribeWindowSeconds() {
        return reputationUnsubscribeWindowSeconds;
    }

    /** unsubscribe count threshold */
    public Long reputationUnsubscribeThreshold() {
        return reputationUnsubscribeThreshold;
    }

    /** quiet period before recovery in seconds */
    public Long reputationRecoveryQuietPeriodSeconds() {
        return reputationRecoveryQuietPeriodSeconds;
    }

    /** successful sends required per recovery point */
    public Long reputationRecoverySuccessesPerPoint() {
        return reputationRecoverySuccessesPerPoint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EffectiveTenantQuotas that = (EffectiveTenantQuotas) o;
        return Objects.equals(this.profileId, that.profileId)
                && Objects.equals(this.profileRef, that.profileRef)
                && Objects.equals(this.profileDisplayName, that.profileDisplayName)
                && this.profileIsActive == that.profileIsActive
                && Objects.equals(this.maxSubmissionListeners, that.maxSubmissionListeners)
                && Objects.equals(this.maxMtaListeners, that.maxMtaListeners)
                && Objects.equals(this.maxDomains, that.maxDomains)
                && Objects.equals(this.maxInboundRoutes, that.maxInboundRoutes)
                && Objects.equals(this.maxListenerCredentials, that.maxListenerCredentials)
                && Objects.equals(this.maxListenerCredentialsPerListener, that.maxListenerCredentialsPerListener)
                && Objects.equals(this.maxScriptSourceBytes, that.maxScriptSourceBytes)
                && Objects.equals(this.maxScriptRevisionsPerListener, that.maxScriptRevisionsPerListener)
                && Objects.equals(this.maxWebhookSubscriptionsPerListener, that.maxWebhookSubscriptionsPerListener)
                && Objects.equals(this.maxSmtpRelays, that.maxSmtpRelays)
                && Objects.equals(this.maxStorageIntegrations, that.maxStorageIntegrations)
                && Objects.equals(this.maxHttpEndpoints, that.maxHttpEndpoints)
                && Objects.equals(this.maxAutoReplyTemplates, that.maxAutoReplyTemplates)
                && Objects.equals(this.maxManualTenantSuppressions, that.maxManualTenantSuppressions)
                && Objects.equals(this.maxRecipientSets, that.maxRecipientSets)
                && Objects.equals(this.maxRecipientSetMembers, that.maxRecipientSetMembers)
                && Objects.equals(this.maxRecipientSetMembersPerSet, that.maxRecipientSetMembersPerSet)
                && Objects.equals(this.maxDedicatedIpLeases, that.maxDedicatedIpLeases)
                && Objects.equals(this.maxDedicatedIpAddresses, that.maxDedicatedIpAddresses)
                && Objects.equals(this.submissionBaseRecipientRatePerMinute, that.submissionBaseRecipientRatePerMinute)
                && Objects.equals(this.submissionBurst, that.submissionBurst)
                && Objects.equals(this.submissionMaxConcurrency, that.submissionMaxConcurrency)
                && Objects.equals(this.submissionMinRateMultiplier, that.submissionMinRateMultiplier)
                && Objects.equals(this.mtaMessageRatePerMinute, that.mtaMessageRatePerMinute)
                && Objects.equals(this.mtaRecipientRatePerMinute, that.mtaRecipientRatePerMinute)
                && Objects.equals(this.mtaTaskRatePerMinute, that.mtaTaskRatePerMinute)
                && Objects.equals(this.mtaBurst, that.mtaBurst)
                && Objects.equals(this.mtaMaxConcurrency, that.mtaMaxConcurrency)
                && Objects.equals(this.mtaRspamdScanningEnabled, that.mtaRspamdScanningEnabled)
                && Objects.equals(this.reputationRecoveryTargetScore, that.reputationRecoveryTargetScore)
                && Objects.equals(this.reputationSpamComplaintWeight, that.reputationSpamComplaintWeight)
                && Objects.equals(this.reputationPolicyViolationWeight, that.reputationPolicyViolationWeight)
                && Objects.equals(this.reputationHardBounceWeight, that.reputationHardBounceWeight)
                && Objects.equals(this.reputationUnsubscribeWeight, that.reputationUnsubscribeWeight)
                && Objects.equals(this.reputationNegativeStreakBonusCap, that.reputationNegativeStreakBonusCap)
                && Objects.equals(this.reputationUnsubscribeWindowSeconds, that.reputationUnsubscribeWindowSeconds)
                && Objects.equals(this.reputationUnsubscribeThreshold, that.reputationUnsubscribeThreshold)
                && Objects.equals(this.reputationRecoveryQuietPeriodSeconds, that.reputationRecoveryQuietPeriodSeconds)
                && Objects.equals(this.reputationRecoverySuccessesPerPoint, that.reputationRecoverySuccessesPerPoint);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.profileId, this.profileRef, this.profileDisplayName, this.profileIsActive, this.maxSubmissionListeners, this.maxMtaListeners, this.maxDomains, this.maxInboundRoutes, this.maxListenerCredentials, this.maxListenerCredentialsPerListener, this.maxScriptSourceBytes, this.maxScriptRevisionsPerListener, this.maxWebhookSubscriptionsPerListener, this.maxSmtpRelays, this.maxStorageIntegrations, this.maxHttpEndpoints, this.maxAutoReplyTemplates, this.maxManualTenantSuppressions, this.maxRecipientSets, this.maxRecipientSetMembers, this.maxRecipientSetMembersPerSet, this.maxDedicatedIpLeases, this.maxDedicatedIpAddresses, this.submissionBaseRecipientRatePerMinute, this.submissionBurst, this.submissionMaxConcurrency, this.submissionMinRateMultiplier, this.mtaMessageRatePerMinute, this.mtaRecipientRatePerMinute, this.mtaTaskRatePerMinute, this.mtaBurst, this.mtaMaxConcurrency, this.mtaRspamdScanningEnabled, this.reputationRecoveryTargetScore, this.reputationSpamComplaintWeight, this.reputationPolicyViolationWeight, this.reputationHardBounceWeight, this.reputationUnsubscribeWeight, this.reputationNegativeStreakBonusCap, this.reputationUnsubscribeWindowSeconds, this.reputationUnsubscribeThreshold, this.reputationRecoveryQuietPeriodSeconds, this.reputationRecoverySuccessesPerPoint);
    }

    @Override
    public String toString() {
        return "EffectiveTenantQuotas[" + "profileId=" + this.profileId + ", " + "profileRef=" + this.profileRef + ", " + "profileDisplayName=" + this.profileDisplayName + ", " + "profileIsActive=" + this.profileIsActive + ", " + "maxSubmissionListeners=" + this.maxSubmissionListeners + ", " + "maxMtaListeners=" + this.maxMtaListeners + ", " + "maxDomains=" + this.maxDomains + ", " + "maxInboundRoutes=" + this.maxInboundRoutes + ", " + "maxListenerCredentials=" + this.maxListenerCredentials + ", " + "maxListenerCredentialsPerListener=" + this.maxListenerCredentialsPerListener + ", " + "maxScriptSourceBytes=" + this.maxScriptSourceBytes + ", " + "maxScriptRevisionsPerListener=" + this.maxScriptRevisionsPerListener + ", " + "maxWebhookSubscriptionsPerListener=" + this.maxWebhookSubscriptionsPerListener + ", " + "maxSmtpRelays=" + this.maxSmtpRelays + ", " + "maxStorageIntegrations=" + this.maxStorageIntegrations + ", " + "maxHttpEndpoints=" + this.maxHttpEndpoints + ", " + "maxAutoReplyTemplates=" + this.maxAutoReplyTemplates + ", " + "maxManualTenantSuppressions=" + this.maxManualTenantSuppressions + ", " + "maxRecipientSets=" + this.maxRecipientSets + ", " + "maxRecipientSetMembers=" + this.maxRecipientSetMembers + ", " + "maxRecipientSetMembersPerSet=" + this.maxRecipientSetMembersPerSet + ", " + "maxDedicatedIpLeases=" + this.maxDedicatedIpLeases + ", " + "maxDedicatedIpAddresses=" + this.maxDedicatedIpAddresses + ", " + "submissionBaseRecipientRatePerMinute=" + this.submissionBaseRecipientRatePerMinute + ", " + "submissionBurst=" + this.submissionBurst + ", " + "submissionMaxConcurrency=" + this.submissionMaxConcurrency + ", " + "submissionMinRateMultiplier=" + this.submissionMinRateMultiplier + ", " + "mtaMessageRatePerMinute=" + this.mtaMessageRatePerMinute + ", " + "mtaRecipientRatePerMinute=" + this.mtaRecipientRatePerMinute + ", " + "mtaTaskRatePerMinute=" + this.mtaTaskRatePerMinute + ", " + "mtaBurst=" + this.mtaBurst + ", " + "mtaMaxConcurrency=" + this.mtaMaxConcurrency + ", " + "mtaRspamdScanningEnabled=" + this.mtaRspamdScanningEnabled + ", " + "reputationRecoveryTargetScore=" + this.reputationRecoveryTargetScore + ", " + "reputationSpamComplaintWeight=" + this.reputationSpamComplaintWeight + ", " + "reputationPolicyViolationWeight=" + this.reputationPolicyViolationWeight + ", " + "reputationHardBounceWeight=" + this.reputationHardBounceWeight + ", " + "reputationUnsubscribeWeight=" + this.reputationUnsubscribeWeight + ", " + "reputationNegativeStreakBonusCap=" + this.reputationNegativeStreakBonusCap + ", " + "reputationUnsubscribeWindowSeconds=" + this.reputationUnsubscribeWindowSeconds + ", " + "reputationUnsubscribeThreshold=" + this.reputationUnsubscribeThreshold + ", " + "reputationRecoveryQuietPeriodSeconds=" + this.reputationRecoveryQuietPeriodSeconds + ", " + "reputationRecoverySuccessesPerPoint=" + this.reputationRecoverySuccessesPerPoint + "]";
    }

    /**
     * Creates a new EffectiveTenantQuotas.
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
    @JsonCreator
    public EffectiveTenantQuotas(String profileId, String profileRef, String profileDisplayName, boolean profileIsActive, Integer maxSubmissionListeners, Integer maxMtaListeners, Integer maxDomains, Integer maxInboundRoutes, Integer maxListenerCredentials, Integer maxListenerCredentialsPerListener, Integer maxScriptSourceBytes, Integer maxScriptRevisionsPerListener, Integer maxWebhookSubscriptionsPerListener, Integer maxSmtpRelays, Integer maxStorageIntegrations, Integer maxHttpEndpoints, Integer maxAutoReplyTemplates, Integer maxManualTenantSuppressions, Integer maxRecipientSets, Integer maxRecipientSetMembers, Integer maxRecipientSetMembersPerSet, Integer maxDedicatedIpLeases, Integer maxDedicatedIpAddresses, Double submissionBaseRecipientRatePerMinute, Integer submissionBurst, Integer submissionMaxConcurrency, Double submissionMinRateMultiplier, Double mtaMessageRatePerMinute, Double mtaRecipientRatePerMinute, Double mtaTaskRatePerMinute, Integer mtaBurst, Integer mtaMaxConcurrency, Boolean mtaRspamdScanningEnabled, Integer reputationRecoveryTargetScore, Integer reputationSpamComplaintWeight, Integer reputationPolicyViolationWeight, Integer reputationHardBounceWeight, Integer reputationUnsubscribeWeight, Integer reputationNegativeStreakBonusCap, Long reputationUnsubscribeWindowSeconds, Long reputationUnsubscribeThreshold, Long reputationRecoveryQuietPeriodSeconds, Long reputationRecoverySuccessesPerPoint) {
        this.profileId = profileId;
        this.profileRef = profileRef;
        this.profileDisplayName = profileDisplayName;
        this.profileIsActive = profileIsActive;
        this.maxSubmissionListeners = maxSubmissionListeners;
        this.maxMtaListeners = maxMtaListeners;
        this.maxDomains = maxDomains;
        this.maxInboundRoutes = maxInboundRoutes;
        this.maxListenerCredentials = maxListenerCredentials;
        this.maxListenerCredentialsPerListener = maxListenerCredentialsPerListener;
        this.maxScriptSourceBytes = maxScriptSourceBytes;
        this.maxScriptRevisionsPerListener = maxScriptRevisionsPerListener;
        this.maxWebhookSubscriptionsPerListener = maxWebhookSubscriptionsPerListener;
        this.maxSmtpRelays = maxSmtpRelays;
        this.maxStorageIntegrations = maxStorageIntegrations;
        this.maxHttpEndpoints = maxHttpEndpoints;
        this.maxAutoReplyTemplates = maxAutoReplyTemplates;
        this.maxManualTenantSuppressions = maxManualTenantSuppressions;
        this.maxRecipientSets = maxRecipientSets;
        this.maxRecipientSetMembers = maxRecipientSetMembers;
        this.maxRecipientSetMembersPerSet = maxRecipientSetMembersPerSet;
        this.maxDedicatedIpLeases = maxDedicatedIpLeases;
        this.maxDedicatedIpAddresses = maxDedicatedIpAddresses;
        this.submissionBaseRecipientRatePerMinute = submissionBaseRecipientRatePerMinute;
        this.submissionBurst = submissionBurst;
        this.submissionMaxConcurrency = submissionMaxConcurrency;
        this.submissionMinRateMultiplier = submissionMinRateMultiplier;
        this.mtaMessageRatePerMinute = mtaMessageRatePerMinute;
        this.mtaRecipientRatePerMinute = mtaRecipientRatePerMinute;
        this.mtaTaskRatePerMinute = mtaTaskRatePerMinute;
        this.mtaBurst = mtaBurst;
        this.mtaMaxConcurrency = mtaMaxConcurrency;
        this.mtaRspamdScanningEnabled = mtaRspamdScanningEnabled;
        this.reputationRecoveryTargetScore = reputationRecoveryTargetScore;
        this.reputationSpamComplaintWeight = reputationSpamComplaintWeight;
        this.reputationPolicyViolationWeight = reputationPolicyViolationWeight;
        this.reputationHardBounceWeight = reputationHardBounceWeight;
        this.reputationUnsubscribeWeight = reputationUnsubscribeWeight;
        this.reputationNegativeStreakBonusCap = reputationNegativeStreakBonusCap;
        this.reputationUnsubscribeWindowSeconds = reputationUnsubscribeWindowSeconds;
        this.reputationUnsubscribeThreshold = reputationUnsubscribeThreshold;
        this.reputationRecoveryQuietPeriodSeconds = reputationRecoveryQuietPeriodSeconds;
        this.reputationRecoverySuccessesPerPoint = reputationRecoverySuccessesPerPoint;
    }
}
