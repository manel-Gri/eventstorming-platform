package com.eventstorming.collaboration.domain;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Événement reçu du Modeling Service. Le type reste une chaîne : un type inconnu
 * (ajouté plus tard par l'autre service) est historisé sans faire échouer la consommation.
 */
public record WorkshopEvent(UUID eventId, String type, UUID workshopId, Instant occurredAt,
                            UUID userId, String userName, Map<String, String> payload) {

    String text(String key) {
        String value = payload.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Champ « " + key + " » absent de l'événement " + type);
        }
        return value;
    }

    UUID uuid(String key) {
        return UUID.fromString(text(key));
    }

    ElementKind elementKind() {
        return ElementKind.valueOf(text("kind"));
    }
}
