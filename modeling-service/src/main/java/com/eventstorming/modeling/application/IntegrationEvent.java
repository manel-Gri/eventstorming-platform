package com.eventstorming.modeling.application;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Contrat publié dans Kafka (topic {@code eventstorming.events}, clé {@code workshopId}).
 * {@code eventId} permet au consommateur d'ignorer un message livré deux fois.
 */
public record IntegrationEvent(UUID eventId, String type, UUID workshopId, Instant occurredAt,
                               UUID userId, String userName, Map<String, String> payload) {
}
