package com.api.repository;

import com.api.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Truy cập bảng users bằng SQL có tham số qua NamedParameterJdbcTemplate. */
@Repository
public class UserRepository {
    private static final String SQL_FIND_BY_EMAIL =
            "SELECT id, full_name, email, phone, password_hash, email_verified, created_at, updated_at, deleted "
                    + "FROM users WHERE email = :email AND deleted = FALSE";

    private static final String SQL_FIND_BY_PHONE =
            "SELECT id, full_name, email, phone, password_hash, email_verified, created_at, updated_at, deleted "
                    + "FROM users WHERE phone = :phone AND deleted = FALSE";

    private static final String SQL_MARK_VERIFIED =
            "UPDATE users SET email_verified = TRUE, updated_at = now() WHERE id = :id";

    private final NamedParameterJdbcTemplate namedJdbc;

    public UserRepository(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    private static final RowMapper<User> MAPPER = (rs, i) -> User.builder()
            .id(rs.getLong("id"))
            .fullName(rs.getString("full_name"))
            .email(rs.getString("email"))
            .phone(rs.getString("phone"))
            .passwordHash(rs.getString("password_hash"))
            .emailVerified(rs.getBoolean("email_verified"))
            .createdAt(rs.getTimestamp("created_at").toInstant())
            .updatedAt(rs.getTimestamp("updated_at").toInstant())
            .deleted(rs.getBoolean("deleted"))
            .build();

    public Optional<User> findByEmail(String email) {
        List<User> r = namedJdbc.query(SQL_FIND_BY_EMAIL, new MapSqlParameterSource("email", email), MAPPER);
        return r.stream().findFirst();
    }

    public Optional<User> findByPhone(String phone) {
        List<User> r = namedJdbc.query(SQL_FIND_BY_PHONE, new MapSqlParameterSource("phone", phone), MAPPER);
        return r.stream().findFirst();
    }

    public void markVerified(Long id) {
        namedJdbc.update(SQL_MARK_VERIFIED, new MapSqlParameterSource("id", id));
    }
}
