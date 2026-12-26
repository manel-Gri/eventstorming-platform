package com.eventstorming.modeling.application;

import com.eventstorming.modeling.domain.Workshop;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Tâche déposée dans RabbitMQ (queue {@code export.jobs}).
 * Elle transporte une copie du board : l'export correspond exactement à l'instant de la demande.
 */
public record ExportTask(UUID jobId, UUID workshopId, String workshopName, ExportFormat format,
                         UUID requestedBy, Instant requestedAt, List<Element> elements, List<Edge> links) {

    public record Element(UUID id, String kind, String label) {
    }

    public record Edge(UUID id, UUID sourceId, UUID targetId) {
    }

    static ExportTask of(Workshop workshop, ExportFormat format, UUID requestedBy, Instant now) {
        return new ExportTask(UUID.randomUUID(), workshop.id(), workshop.name(), format, requestedBy, now,
                workshop.elements().stream().map(e -> new Element(e.id(), e.kind().name(), e.label())).toList(),
                workshop.links().stream().map(l -> new Edge(l.id(), l.sourceId(), l.targetId())).toList());
    }
}
