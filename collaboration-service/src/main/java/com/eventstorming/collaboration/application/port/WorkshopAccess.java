package com.eventstorming.collaboration.application.port;

import java.util.UUID;

/** Vérifie auprès du Modeling Service que le workshop existe et que l'utilisateur courant en est membre. */
public interface WorkshopAccess {

    void requireAccess(UUID workshopId, String bearerToken);
}
