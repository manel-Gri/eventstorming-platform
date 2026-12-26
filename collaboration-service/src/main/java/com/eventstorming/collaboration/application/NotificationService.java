package com.eventstorming.collaboration.application;

import com.eventstorming.collaboration.application.port.NotificationRepository;
import com.eventstorming.collaboration.application.port.UnitOfWork;
import com.eventstorming.collaboration.domain.Notification;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

public class NotificationService {

    private static final int MAX_NOTIFICATIONS = 50;

    private final NotificationRepository notifications;
    private final UnitOfWork unitOfWork;

    public NotificationService(NotificationRepository notifications, UnitOfWork unitOfWork) {
        this.notifications = notifications;
        this.unitOfWork = unitOfWork;
    }

    public void process(NotificationTask task) {
        unitOfWork.execute(() -> task.recipientIds().forEach(recipientId -> notifications.save(
                new Notification(idFor(task, recipientId), recipientId, task.workshopId(), task.workshopName(),
                        task.message(), task.createdAt(), false))));
    }

    public List<Notification> list(UUID userId) {
        return notifications.findLatest(userId, MAX_NOTIFICATIONS);
    }

    public void markRead(UUID notificationId, UUID userId) {
        if (!notifications.markRead(notificationId, userId)) {
            throw new NotFoundException("Notification introuvable.");
        }
    }

    public void markAllRead(UUID userId) {
        notifications.markAllRead(userId);
    }

    /** Identifiant stable : une tâche relivrée retombe sur la même notification. */
    private static UUID idFor(NotificationTask task, UUID recipientId) {
        return UUID.nameUUIDFromBytes((task.taskId() + ":" + recipientId).getBytes(StandardCharsets.UTF_8));
    }
}
