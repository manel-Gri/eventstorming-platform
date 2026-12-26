package com.eventstorming.collaboration.domain;

import java.time.Instant;
import java.util.UUID;

/** Résultat d'un export, prêt à être téléchargé. */
public record ExportDocument(UUID id, UUID workshopId, UUID requestedBy, ExportFormat format, String content,
                             Instant requestedAt, Instant completedAt) {

    public String fileName() {
        return "workshop-" + id + "." + format.extension();
    }
}
