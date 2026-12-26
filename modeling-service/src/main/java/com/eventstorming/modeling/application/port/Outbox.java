package com.eventstorming.modeling.application.port;

import com.eventstorming.modeling.application.ExportTask;
import com.eventstorming.modeling.application.IntegrationEvent;
import com.eventstorming.modeling.application.NotificationTask;

/**
 * Messages à publier, enregistrés dans la même transaction que la modification métier.
 * Ainsi, un événement n'est jamais perdu, et jamais publié pour une modification annulée.
 */
public interface Outbox {

    void event(IntegrationEvent event);

    void exportTask(ExportTask task);

    void notificationTask(NotificationTask task);
}
