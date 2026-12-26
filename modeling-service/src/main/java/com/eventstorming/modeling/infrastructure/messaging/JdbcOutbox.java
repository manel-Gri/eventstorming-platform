package com.eventstorming.modeling.infrastructure.messaging;

import com.eventstorming.modeling.application.ExportTask;
import com.eventstorming.modeling.application.IntegrationEvent;
import com.eventstorming.modeling.application.NotificationTask;
import com.eventstorming.modeling.application.port.Outbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Enregistre les messages dans la table outbox ; {@link OutboxRelay} les publie ensuite. */
@Component
public class JdbcOutbox implements Outbox {

    enum Channel { KAFKA, RABBITMQ }

    private final JdbcClient jdbc;
    private final ObjectMapper json;

    public JdbcOutbox(JdbcClient jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void event(IntegrationEvent event) {
        insert(Channel.KAFKA, MessagingConfig.EVENTS_TOPIC, event.workshopId().toString(), event);
    }

    @Override
    public void exportTask(ExportTask task) {
        insert(Channel.RABBITMQ, MessagingConfig.EXPORT_QUEUE, task.jobId().toString(), task);
    }

    @Override
    public void notificationTask(NotificationTask task) {
        insert(Channel.RABBITMQ, MessagingConfig.NOTIFICATION_QUEUE, task.taskId().toString(), task);
    }

    private void insert(Channel channel, String destination, String key, Object message) {
        jdbc.sql("""
                        insert into outbox (channel, destination, message_key, payload)
                        values (:channel, :destination, :messageKey, :payload)""")
                .param("channel", channel.name())
                .param("destination", destination)
                .param("messageKey", key)
                .param("payload", serialize(message))
                .update();
    }

    private String serialize(Object message) {
        try {
            return json.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Message non sérialisable : " + message.getClass().getSimpleName(), e);
        }
    }
}
