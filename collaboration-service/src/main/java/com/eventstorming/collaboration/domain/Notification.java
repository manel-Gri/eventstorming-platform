package com.eventstorming.collaboration.domain;

import java.time.Instant;
import java.util.UUID;

public record Notification(UUID id, UUID recipientId, UUID workshopId, String workshopName, String message,
                           Instant createdAt, boolean read) {
}
