package com.eventstorming.collaboration.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Tâche reçue de la queue RabbitMQ {@code notifications.queue}. */
public record NotificationTask(UUID taskId, UUID workshopId, String workshopName, List<UUID> recipientIds,
                               String message, Instant createdAt) {
}
