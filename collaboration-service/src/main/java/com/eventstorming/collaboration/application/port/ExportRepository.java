package com.eventstorming.collaboration.application.port;

import com.eventstorming.collaboration.domain.ExportDocument;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExportRepository {

    /** Sans effet si l'export existe déjà. */
    void save(ExportDocument document);

    Optional<ExportDocument> findById(UUID id);

    List<ExportDocument> findByWorkshop(UUID workshopId);
}
