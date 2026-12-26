package com.eventstorming.modeling.application.port;

import com.eventstorming.modeling.application.WorkshopSummary;
import com.eventstorming.modeling.domain.Workshop;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkshopRepository {

    Optional<Workshop> findById(UUID id);

    /** Verrouille le workshop jusqu'à la fin de la transaction, pour sérialiser les modifications concurrentes. */
    Optional<Workshop> findByIdForUpdate(UUID id);

    List<WorkshopSummary> findSummariesByMember(UUID userId);

    void save(Workshop workshop);
}
