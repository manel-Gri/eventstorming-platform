package com.eventstorming.collaboration.infrastructure.persistence;

import com.eventstorming.collaboration.application.port.ExportRepository;
import com.eventstorming.collaboration.domain.ExportDocument;
import com.eventstorming.collaboration.domain.ExportFormat;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcExportRepository implements ExportRepository {

    private final JdbcClient jdbc;

    public JdbcExportRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(ExportDocument document) {
        jdbc.sql("""
                        insert into export_document
                            (id, workshop_id, requested_by, format, content, requested_at, completed_at)
                        values (:id, :workshopId, :requestedBy, :format, :content, :requestedAt, :completedAt)
                        on conflict (id) do nothing""")
                .param("id", document.id())
                .param("workshopId", document.workshopId())
                .param("requestedBy", document.requestedBy())
                .param("format", document.format().name())
                .param("content", document.content())
                .param("requestedAt", Timestamp.from(document.requestedAt()))
                .param("completedAt", Timestamp.from(document.completedAt()))
                .update();
    }

    @Override
    public Optional<ExportDocument> findById(UUID id) {
        return jdbc.sql("select * from export_document where id = :id")
                .param("id", id)
                .query(JdbcExportRepository::toDocument)
                .optional();
    }

    @Override
    public List<ExportDocument> findByWorkshop(UUID workshopId) {
        return jdbc.sql("""
                        select * from export_document
                        where workshop_id = :workshopId
                        order by completed_at desc
                        limit 20""")
                .param("workshopId", workshopId)
                .query(JdbcExportRepository::toDocument)
                .list();
    }

    private static ExportDocument toDocument(ResultSet row, int index) throws SQLException {
        return new ExportDocument(
                row.getObject("id", UUID.class),
                row.getObject("workshop_id", UUID.class),
                row.getObject("requested_by", UUID.class),
                ExportFormat.valueOf(row.getString("format")),
                row.getString("content"),
                row.getTimestamp("requested_at").toInstant(),
                row.getTimestamp("completed_at").toInstant());
    }
}
