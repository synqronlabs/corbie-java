package sh.corbie.admin;

import sh.corbie.admin.internal.Java8;
import sh.corbie.admin.model.CreateTenantSuppressionRequest;
import sh.corbie.admin.model.SuppressionReason;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateTenantSuppressionRequestTest {
    @Test
    void requiresAValidMailbox() {
        assertThrows(IllegalArgumentException.class, () -> CreateTenantSuppressionRequest.builder().build());
        assertThrows(IllegalArgumentException.class, () -> CreateTenantSuppressionRequest.builder()
                .emailAddress("not-a-mailbox").build());
        assertThrows(IllegalArgumentException.class, () -> CreateTenantSuppressionRequest.builder()
                .emailAddress(Java8.repeat("a", 256) + "@example.com").build());
    }

    @Test
    void acceptsAValidBody() {
        assertDoesNotThrow(() -> CreateTenantSuppressionRequest.builder()
                .emailAddress("user@example.com")
                .reason(SuppressionReason.UNSUBSCRIBE)
                .build());
    }
}
