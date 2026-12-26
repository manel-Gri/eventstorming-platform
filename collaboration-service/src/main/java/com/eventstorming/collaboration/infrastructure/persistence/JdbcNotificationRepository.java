package com.eventstorming.collaboration.infrastructure.persistence;

import com.eventstorming.collaboration.application.port.NotificationRepository;
import com.eventstorming.collaboration.domain.Notification;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcNotificationRepository implements NotificationRepository {

    private final JdbcClient jdbc;

    public JdbcNotificationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(Notification notification) {
        jdbc.sql("""
                        insert into notification
                            (id, recipient_id, workshop_id, workshop_name, message, created_at, is_read)
                        values (:id, :recipientId, :workshopId, :workshopName, :message, :createdAt, :read)
                        on conflict (id) do nothing""")
                .param("id", notification.id())
                .param("recipientId", notification.recipientId())
                .param("workshopId", notification.workshopId())
                .param("workshopName", notification.workshopName())
                .param("message", notification.message())
                .param("createdAt", Timestamp.from(notification.createdAt()))
                .param("read", notification.read())
                .update();
    }

    @Override
    public List<Notification> findLatest(UUID recipientId, int limit) {
        return jdbc.sql("""
                        select * from notification
                        where recipient_id = :recipientId
                        order by created_at desc
                        limit :limit""")
                .param("recipientId", recipientId)
                .param("limit", limit)
                .query((row, index) -> new Notification(
                        row.getObject("id", UUID.class),
                        row.getObject("recipient_id", UUID.class),
                        row.getObject("workshop_id", UUID.class),
                        row.getString("workshop_name"),
                        row.getString("message"),
                        row.getTimestamp("created_at").toInstant(),
                        row.getBoolean("is_read")))
                .list();
    }

    @Override
    public boolean markRead(UUID notificationId, UUID recipientId) {
        return jdbc.sql("update notification set is_read = true where id = :id and recipient_id = :recipientId")
                .param("id", notificationId)
                .param("recipientId", recipientId)
                .update() == 1;
    }

    @Override
    public void markAllRead(UUID recipientId) {
        jdbc.sql("update notification set is_read = true where recipient_id = :recipientId and not is_read")
                .param("recipientId", recipientId)
                .update();
    }
}
