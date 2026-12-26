package com.eventstorming.modeling.infrastructure.persistence;

import com.eventstorming.modeling.application.port.UserRepository;
import com.eventstorming.modeling.domain.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {

    private final JdbcClient jdbc;

    public JdbcUserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jdbc.sql("select * from app_user where email = :email")
                .param("email", email)
                .query(JdbcUserRepository::toUser)
                .optional();
    }

    @Override
    public List<User> findAllById(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return jdbc.sql("select * from app_user where id in (:ids) order by name")
                .param("ids", ids)
                .query(JdbcUserRepository::toUser)
                .list();
    }

    @Override
    public boolean insert(User user) {
        return jdbc.sql("""
                        insert into app_user (id, name, email, password_hash, created_at)
                        values (:id, :name, :email, :passwordHash, :createdAt)
                        on conflict (email) do nothing""")
                .param("id", user.id())
                .param("name", user.name())
                .param("email", user.email())
                .param("passwordHash", user.passwordHash())
                .param("createdAt", Timestamp.from(user.createdAt()))
                .update() == 1;
    }

    private static User toUser(ResultSet row, int index) throws SQLException {
        return new User(row.getObject("id", UUID.class), row.getString("name"), row.getString("email"),
                row.getString("password_hash"), row.getTimestamp("created_at").toInstant());
    }
}
