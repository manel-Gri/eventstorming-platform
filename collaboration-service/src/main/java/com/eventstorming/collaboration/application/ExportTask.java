package com.eventstorming.collaboration.application;

import com.eventstorming.collaboration.domain.Board;
import com.eventstorming.collaboration.domain.ExportFormat;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Tâche reçue de la queue RabbitMQ {@code export.jobs}. */
public record ExportTask(UUID jobId, UUID workshopId, String workshopName, ExportFormat format, UUID requestedBy,
                         Instant requestedAt, List<Board.Element> elements, List<Board.Edge> links) {
}
