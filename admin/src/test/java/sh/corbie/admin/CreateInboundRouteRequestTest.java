package sh.corbie.admin;

import sh.corbie.admin.internal.Java8;
import sh.corbie.admin.model.CreateInboundRouteRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreateInboundRouteRequestTest {
    private static final String LISTENER_ID = "00000000-0000-0000-0000-000000000000";

    @Test
    void requiresListenerAndDomain() {
        assertThrows(IllegalArgumentException.class, () -> CreateInboundRouteRequest.builder()
                .domainName("example.com").build());
        assertThrows(IllegalArgumentException.class, () -> CreateInboundRouteRequest.builder()
                .mtaListenerId(LISTENER_ID).build());
    }

    @Test
    void requiresAValidListenerUuid() {
        assertThrows(IllegalArgumentException.class, () -> CreateInboundRouteRequest.builder()
                .mtaListenerId("listener-1").domainName("example.com").build());
    }

    @Test
    void enforcesTheSchemaDomainNameLength() {
        assertThrows(IllegalArgumentException.class, () -> CreateInboundRouteRequest.builder()
                .mtaListenerId(LISTENER_ID)
                .domainName(Java8.repeat("a", 256)).build());
    }

    @Test
    void acceptsAValidBody() {
        assertDoesNotThrow(() -> CreateInboundRouteRequest.builder()
                .mtaListenerId(LISTENER_ID)
                .domainName("example.com")
                .onboardDomainIfMissing(true)
                .build());
    }
}
