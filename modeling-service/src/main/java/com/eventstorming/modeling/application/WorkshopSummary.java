package com.eventstorming.modeling.application;

import java.time.Instant;
import java.util.UUID;

/** Vue de lecture pour la liste des workshops. */
public record WorkshopSummary(UUID id, String name, String description, UUID ownerId, Instant createdAt,
                              int elementCount, int memberCount) {
}
