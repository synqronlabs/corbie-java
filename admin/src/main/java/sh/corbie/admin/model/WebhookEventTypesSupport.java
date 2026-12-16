package sh.corbie.admin.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Validation shared by webhook-subscription request and response models.
 */
final class WebhookEventTypesSupport {
    private WebhookEventTypesSupport() {
    }

    static List<WebhookEventType> copyAndValidate(List<WebhookEventType> eventTypes, String field) {
        if (eventTypes == null) {
            throw new IllegalArgumentException(field + " is required");
        }
        List<WebhookEventType> copy = new ArrayList<WebhookEventType>(eventTypes.size());
        for (WebhookEventType eventType : eventTypes) {
            if (eventType == null) {
                throw new IllegalArgumentException(field + " must not contain null entries");
            }
            copy.add(eventType);
        }
        if (copy.isEmpty()) {
            throw new IllegalArgumentException(field + " must contain at least one event type");
        }
        if (copy.size() > 3) {
            throw new IllegalArgumentException(field + " must contain at most 3 event types");
        }
        if (copy.contains(WebhookEventType.ALL) && copy.size() != 1) {
            throw new IllegalArgumentException(field + " must be exactly [\"*\"] when selecting every event type");
        }
        return Collections.unmodifiableList(copy);
    }
}
