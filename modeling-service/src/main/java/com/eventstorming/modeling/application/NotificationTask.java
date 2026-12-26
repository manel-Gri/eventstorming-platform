package com.eventstorming.modeling.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Tâche déposée dans RabbitMQ (queue {@code notifications.queue}). */
public record NotificationTask(UUID taskId, UUID workshopId, String workshopName, List<UUID> recipientIds,
                               String message, Instant createdAt) {
}
