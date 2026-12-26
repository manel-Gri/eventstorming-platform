package com.eventstorming.collaboration.infrastructure.messaging;

import com.eventstorming.collaboration.application.ExportService;
import com.eventstorming.collaboration.application.ExportTask;
import com.eventstorming.collaboration.application.NotificationService;
import com.eventstorming.collaboration.application.NotificationTask;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** RabbitMQ (work queue) : chaque tâche est traitée une fois, en arrière-plan. */
@Component
public class TaskListener {

    private final ExportService exports;
    private final NotificationService notifications;
    private final ObjectMapper json;

    public TaskListener(ExportService exports, NotificationService notifications, ObjectMapper json) {
        this.exports = exports;
        this.notifications = notifications;
        this.json = json;
    }

    @RabbitListener(queues = MessagingConfig.EXPORT_QUEUE)
    public void onExport(String message) throws JsonProcessingException {
        exports.process(json.readValue(message, ExportTask.class));
    }

    @RabbitListener(queues = MessagingConfig.NOTIFICATION_QUEUE)
    public void onNotification(String message) throws JsonProcessingException {
        notifications.process(json.readValue(message, NotificationTask.class));
    }
}
