package com.eventstorming.collaboration.application;

import com.eventstorming.collaboration.application.port.ExportRepository;
import com.eventstorming.collaboration.application.port.JsonExporter;
import com.eventstorming.collaboration.application.port.NotificationRepository;
import com.eventstorming.collaboration.application.port.UnitOfWork;
import com.eventstorming.collaboration.application.port.WorkshopAccess;
import com.eventstorming.collaboration.domain.Board;
import com.eventstorming.collaboration.domain.ExportDocument;
import com.eventstorming.collaboration.domain.Notification;
import com.eventstorming.collaboration.domain.PlantUmlRenderer;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ExportService {

    private final ExportRepository exports;
    private final NotificationRepository notifications;
    private final JsonExporter jsonExporter;
    private final WorkshopAccess access;
    private final UnitOfWork unitOfWork;
    private final Clock clock;

    public ExportService(ExportRepository exports, NotificationRepository notifications, JsonExporter jsonExporter,
                         WorkshopAccess access, UnitOfWork unitOfWork, Clock clock) {
        this.exports = exports;
        this.notifications = notifications;
        this.jsonExporter = jsonExporter;
        this.access = access;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    /** Idempotent : rejouer la même tâche ne crée ni second export ni seconde notification. */
    public void process(ExportTask task) {
        String content = switch (task.format()) {
            case JSON -> jsonExporter.render(task);
            case PLANTUML -> PlantUmlRenderer.render(task.workshopName(), new Board(task.elements(), task.links()));
        };
        Instant now = clock.instant();
        unitOfWork.execute(() -> {
            exports.save(new ExportDocument(task.jobId(), task.workshopId(), task.requestedBy(), task.format(), content,
                    task.requestedAt(), now));
            notifications.save(new Notification(task.jobId(), task.requestedBy(), task.workshopId(),
                    task.workshopName(), "Votre export " + task.format() + " est prêt.", now, false));
        });
    }

    public List<ExportDocument> list(UUID workshopId, String bearerToken) {
        access.requireAccess(workshopId, bearerToken);
        return exports.findByWorkshop(workshopId);
    }

    public ExportDocument get(UUID exportId, String bearerToken) {
        ExportDocument document = exports.findById(exportId)
                .orElseThrow(() -> new NotFoundException("Export introuvable ou encore en cours de génération."));
        access.requireAccess(document.workshopId(), bearerToken);
        return document;
    }
}
