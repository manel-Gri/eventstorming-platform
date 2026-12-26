package com.eventstorming.collaboration.application;

import com.eventstorming.collaboration.application.port.ActivityRepository;
import com.eventstorming.collaboration.application.port.UnitOfWork;
import com.eventstorming.collaboration.application.port.WorkshopAccess;
import com.eventstorming.collaboration.domain.ActivityLog;
import com.eventstorming.collaboration.domain.Board;
import com.eventstorming.collaboration.domain.EventStormingValidator;
import com.eventstorming.collaboration.domain.ValidationReport;
import com.eventstorming.collaboration.domain.WorkshopEvent;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

/** Historise chaque événement du workshop et revalide le modèle. */
public class ActivityService {

    private static final int MAX_ACTIVITIES = 200;

    /** L'historique le plus récent d'abord, avec le résultat de la dernière validation. */
    public record Timeline(ValidationReport validation, List<ActivityLog> activities) {
    }

    private final ActivityRepository repository;
    private final WorkshopAccess access;
    private final UnitOfWork unitOfWork;
    private final Clock clock;

    public ActivityService(ActivityRepository repository, WorkshopAccess access, UnitOfWork unitOfWork, Clock clock) {
        this.repository = repository;
        this.access = access;
        this.unitOfWork = unitOfWork;
        this.clock = clock;
    }

    /** Idempotent : Kafka peut livrer deux fois le même message, il n'est traité qu'une fois. */
    public void record(WorkshopEvent event) {
        unitOfWork.execute(() -> {
            if (!repository.append(ActivityLog.from(event))) {
                return;
            }
            Board board = repository.loadBoard(event.workshopId()).apply(event);
            repository.saveBoard(event.workshopId(), board);
            repository.saveReport(EventStormingValidator.validate(event.workshopId(), board, clock.instant()));
        });
    }

    public Timeline timeline(UUID workshopId, String bearerToken) {
        access.requireAccess(workshopId, bearerToken);
        // Juste après la création, le premier événement peut être encore en route : on valide un board vide.
        ValidationReport report = repository.findReport(workshopId)
                .orElseGet(() -> EventStormingValidator.validate(workshopId, Board.EMPTY, clock.instant()));
        return new Timeline(report, repository.findLatest(workshopId, MAX_ACTIVITIES));
    }
}
