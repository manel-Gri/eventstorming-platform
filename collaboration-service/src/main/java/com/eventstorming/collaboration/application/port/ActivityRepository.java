package com.eventstorming.collaboration.application.port;

import com.eventstorming.collaboration.domain.ActivityLog;
import com.eventstorming.collaboration.domain.Board;
import com.eventstorming.collaboration.domain.ValidationReport;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Historique, copie du board et dernier rapport de validation d'un workshop. */
public interface ActivityRepository {

    /** @return false si cet événement a déjà été enregistré */
    boolean append(ActivityLog activity);

    List<ActivityLog> findLatest(UUID workshopId, int limit);

    Board loadBoard(UUID workshopId);

    void saveBoard(UUID workshopId, Board board);

    Optional<ValidationReport> findReport(UUID workshopId);

    void saveReport(ValidationReport report);
}
