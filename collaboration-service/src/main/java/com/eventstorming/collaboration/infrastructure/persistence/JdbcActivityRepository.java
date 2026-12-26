package com.eventstorming.collaboration.infrastructure.persistence;

import com.eventstorming.collaboration.application.port.ActivityRepository;
import com.eventstorming.collaboration.domain.ActivityLog;
import com.eventstorming.collaboration.domain.Board;
import com.eventstorming.collaboration.domain.ValidationReport;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcActivityRepository implements ActivityRepository {

    private final JdbcClient jdbc;
    private final JsonColumns json;

    JdbcActivityRepository(JdbcClient jdbc, JsonColumns json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public boolean append(ActivityLog activity) {
        return jdbc.sql("""
                        insert into activity_log (id, workshop_id, type, user_id, user_name, summary, occurred_at)
                        values (:id, :workshopId, :type, :userId, :userName, :summary, :occurredAt)
                        on conflict (id) do nothing""")
                .param("id", activity.id())
                .param("workshopId", activity.workshopId())
                .param("type", activity.type())
                .param("userId", activity.userId())
                .param("userName", activity.userName())
                .param("summary", activity.summary())
                .param("occurredAt", Timestamp.from(activity.occurredAt()))
                .update() == 1;
    }

    @Override
    public List<ActivityLog> findLatest(UUID workshopId, int limit) {
        return jdbc.sql("select * from activity_log where workshop_id = :workshopId order by seq desc limit :limit")
                .param("workshopId", workshopId)
                .param("limit", limit)
                .query((row, index) -> new ActivityLog(
                        row.getObject("id", UUID.class),
                        row.getObject("workshop_id", UUID.class),
                        row.getString("type"),
                        row.getObject("user_id", UUID.class),
                        row.getString("user_name"),
                        row.getString("summary"),
                        row.getTimestamp("occurred_at").toInstant()))
                .list();
    }

    @Override
    public Board loadBoard(UUID workshopId) {
        return jdbc.sql("select board from board_projection where workshop_id = :workshopId")
                .param("workshopId", workshopId)
                .query((row, index) -> json.read(row.getString("board"), Board.class))
                .optional()
                .orElse(Board.EMPTY);
    }

    @Override
    public void saveBoard(UUID workshopId, Board board) {
        jdbc.sql("""
                        insert into board_projection (workshop_id, board)
                        values (:workshopId, cast(:board as jsonb))
                        on conflict (workshop_id) do update set board = excluded.board""")
                .param("workshopId", workshopId)
                .param("board", json.write(board))
                .update();
    }

    @Override
    public Optional<ValidationReport> findReport(UUID workshopId) {
        return jdbc.sql("select report from validation_report where workshop_id = :workshopId")
                .param("workshopId", workshopId)
                .query((row, index) -> json.read(row.getString("report"), ValidationReport.class))
                .optional();
    }

    @Override
    public void saveReport(ValidationReport report) {
        jdbc.sql("""
                        insert into validation_report (workshop_id, status, report)
                        values (:workshopId, :status, cast(:report as jsonb))
                        on conflict (workshop_id) do update
                        set status = excluded.status, report = excluded.report""")
                .param("workshopId", report.workshopId())
                .param("status", report.status().name())
                .param("report", json.write(report))
                .update();
    }
}
