package sh.corbie.admin;

import sh.corbie.admin.model.ReplaceSendingDomainPolicyRequest;
import sh.corbie.admin.model.SendingDomainPolicyGrantRequest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SendingDomainPolicyRequestTest {
    private static final String DOMAIN_ID = "00000000-0000-0000-0000-000000000000";

    @Test
    void requiresAGrantList() {
        assertThrows(IllegalArgumentException.class, () -> ReplaceSendingDomainPolicyRequest.builder().build());
    }

    @Test
    void rejectsNullGrantEntries() {
        List<SendingDomainPolicyGrantRequest> grants = new ArrayList<>();
        grants.add(null);
        assertThrows(IllegalArgumentException.class, () -> ReplaceSendingDomainPolicyRequest.builder()
                .grants(grants).build());
    }

    @Test
    void grantRequiresDomain() {
        assertThrows(IllegalArgumentException.class, () -> SendingDomainPolicyGrantRequest.builder()
                .build());
        assertThrows(IllegalArgumentException.class, () -> SendingDomainPolicyGrantRequest.builder()
                .domainId("domain-1").build());
    }

    @Test
    void acceptsAnEmptyGrantListToClearThePolicy() {
        assertDoesNotThrow(() -> ReplaceSendingDomainPolicyRequest.builder().grants(List.of()).build());
    }

    @Test
    void acceptsAValidGrant() {
        assertDoesNotThrow(() -> ReplaceSendingDomainPolicyRequest.builder()
                .grants(List.of(SendingDomainPolicyGrantRequest.builder()
                        .domainId(DOMAIN_ID)
                        .build()))
                .build());
    }
}
