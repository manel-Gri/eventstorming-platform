package com.eventstorming.collaboration.application.port;

import com.eventstorming.collaboration.domain.Notification;
import java.util.List;
import java.util.UUID;

public interface NotificationRepository {

    /** Sans effet si la notification existe déjà. */
    void save(Notification notification);

    List<Notification> findLatest(UUID recipientId, int limit);

    /** @return false si aucune notification de cet utilisateur ne porte cet identifiant */
    boolean markRead(UUID notificationId, UUID recipientId);

    void markAllRead(UUID recipientId);
}
