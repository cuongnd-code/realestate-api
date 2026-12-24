package com.api.repository;

import com.api.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Truy cập DB qua Stored Procedure (CALL sp_*) cho ghi và Function (fn_*) cho đọc. */
@Repository
public class UserRepository {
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
        List<User> r = namedJdbc.query("SELECT * FROM fn_user_find_by_email(:email)",
                new MapSqlParameterSource("email", email), MAPPER);
        return r.stream().findFirst();
    }

    public Optional<User> findByPhone(String phone) {
        List<User> r = namedJdbc.query("SELECT * FROM fn_user_find_by_phone(:phone)",
                new MapSqlParameterSource("phone", phone), MAPPER);
        return r.stream().findFirst();
    }

    public void markVerified(Long id) {
        namedJdbc.update("CALL sp_user_mark_verified(:id)",
                new MapSqlParameterSource("id", id));
    }
}
