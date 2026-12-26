package com.eventstorming.modeling.infrastructure.persistence;

import com.eventstorming.modeling.application.WorkshopSummary;
import com.eventstorming.modeling.application.port.WorkshopRepository;
import com.eventstorming.modeling.domain.BoardElement;
import com.eventstorming.modeling.domain.ElementKind;
import com.eventstorming.modeling.domain.Link;
import com.eventstorming.modeling.domain.Position;
import com.eventstorming.modeling.domain.Workshop;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Persiste l'agrégat Workshop en n'écrivant que ce qui a changé. */
@Repository
public class JdbcWorkshopRepository implements WorkshopRepository {

    private final JdbcClient jdbc;

    public JdbcWorkshopRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Workshop> findById(UUID id) {
        return load(id, "");
    }

    @Override
    public Optional<Workshop> findByIdForUpdate(UUID id) {
        return load(id, " for update");
    }

    private Optional<Workshop> load(UUID id, String lock) {
        return jdbc.sql("select * from workshop where id = :id" + lock)
                .param("id", id)
                .query((row, index) -> Workshop.restore(
                        id,
                        row.getString("name"),
                        row.getString("description"),
                        row.getObject("owner_id", UUID.class),
                        row.getTimestamp("created_at").toInstant(),
                        memberIds(id),
                        elements(id),
                        links(id)))
                .optional();
    }

    @Override
    public List<WorkshopSummary> findSummariesByMember(UUID userId) {
        return jdbc.sql("""
                        select w.*,
                               (select count(*) from board_element e where e.workshop_id = w.id) as element_count,
                               (select count(*) from workshop_member c where c.workshop_id = w.id) as member_count
                        from workshop w
                        join workshop_member m on m.workshop_id = w.id
                        where m.user_id = :userId
                        order by w.created_at desc""")
                .param("userId", userId)
                .query((row, index) -> new WorkshopSummary(
                        row.getObject("id", UUID.class),
                        row.getString("name"),
                        row.getString("description"),
                        row.getObject("owner_id", UUID.class),
                        row.getTimestamp("created_at").toInstant(),
                        row.getInt("element_count"),
                        row.getInt("member_count")))
                .list();
    }

    @Override
    public void save(Workshop workshop) {
        jdbc.sql("""
                        insert into workshop (id, name, description, owner_id, created_at)
                        values (:id, :name, :description, :ownerId, :createdAt)
                        on conflict (id) do nothing""")
                .param("id", workshop.id())
                .param("name", workshop.name())
                .param("description", workshop.description())
                .param("ownerId", workshop.ownerId())
                .param("createdAt", Timestamp.from(workshop.createdAt()))
                .update();
        saveMembers(workshop);
        saveElements(workshop);
        saveLinks(workshop);
    }

    private void saveMembers(Workshop workshop) {
        Set<UUID> stored = new HashSet<>(memberIds(workshop.id()));
        workshop.memberIds().stream().filter(userId -> !stored.contains(userId)).forEach(userId ->
                jdbc.sql("insert into workshop_member (workshop_id, user_id) values (:workshopId, :userId)")
                        .param("workshopId", workshop.id())
                        .param("userId", userId)
                        .update());
    }

    private void saveElements(Workshop workshop) {
        Map<UUID, BoardElement> stored = new HashMap<>();
        elements(workshop.id()).forEach(element -> stored.put(element.id(), element));
        for (BoardElement element : workshop.elements()) {
            if (!element.equals(stored.remove(element.id()))) {
                jdbc.sql("""
                                insert into board_element (id, workshop_id, kind, label, x, y)
                                values (:id, :workshopId, :kind, :label, :x, :y)
                                on conflict (id) do update
                                set label = excluded.label, x = excluded.x, y = excluded.y""")
                        .param("id", element.id())
                        .param("workshopId", workshop.id())
                        .param("kind", element.kind().name())
                        .param("label", element.label())
                        .param("x", element.position().x())
                        .param("y", element.position().y())
                        .update();
            }
        }
        stored.keySet().forEach(id -> jdbc.sql("delete from board_element where id = :id").param("id", id).update());
    }

    private void saveLinks(Workshop workshop) {
        Map<UUID, Link> stored = new HashMap<>();
        links(workshop.id()).forEach(link -> stored.put(link.id(), link));
        for (Link link : workshop.links()) {
            if (stored.remove(link.id()) == null) {
                jdbc.sql("""
                                insert into link (id, workshop_id, source_id, target_id)
                                values (:id, :workshopId, :sourceId, :targetId)""")
                        .param("id", link.id())
                        .param("workshopId", workshop.id())
                        .param("sourceId", link.sourceId())
                        .param("targetId", link.targetId())
                        .update();
            }
        }
        stored.keySet().forEach(id -> jdbc.sql("delete from link where id = :id").param("id", id).update());
    }

    private List<UUID> memberIds(UUID workshopId) {
        return jdbc.sql("select user_id from workshop_member where workshop_id = :workshopId")
                .param("workshopId", workshopId)
                .query((row, index) -> row.getObject("user_id", UUID.class))
                .list();
    }

    private List<BoardElement> elements(UUID workshopId) {
        return jdbc.sql("select * from board_element where workshop_id = :workshopId order by seq")
                .param("workshopId", workshopId)
                .query((row, index) -> BoardElement.of(
                        row.getObject("id", UUID.class),
                        ElementKind.valueOf(row.getString("kind")),
                        row.getString("label"),
                        new Position(row.getDouble("x"), row.getDouble("y"))))
                .list();
    }

    private List<Link> links(UUID workshopId) {
        return jdbc.sql("select * from link where workshop_id = :workshopId order by seq")
                .param("workshopId", workshopId)
                .query((row, index) -> new Link(
                        row.getObject("id", UUID.class),
                        row.getObject("source_id", UUID.class),
                        row.getObject("target_id", UUID.class)))
                .list();
    }
}
