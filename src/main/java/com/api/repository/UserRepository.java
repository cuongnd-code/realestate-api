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

    private final NamedParameterJdbcTemplate namedJdbc;

    public UserRepository(NamedParameterJdbcTemplate namedJdbc) {
        this.namedJdbc = namedJdbc;
    }

    private static final RowMapper<User> USER_ROW_MAPPER = (resultSet, rowNum) -> User.builder()
            .id(resultSet.getLong("id"))
            .fullName(resultSet.getString("full_name"))
            .email(resultSet.getString("email"))
            .phone(resultSet.getString("phone"))
            .passwordHash(resultSet.getString("password_hash"))
            .emailVerified(resultSet.getBoolean("email_verified"))
            .createdAt(resultSet.getTimestamp("created_at").toInstant())
            .updatedAt(resultSet.getTimestamp("updated_at").toInstant())
            .deleted(resultSet.getBoolean("deleted"))
            .build();

    public Optional<User> findByEmail(String email) {
        List<User> matchedUsersByEmail = namedJdbc.query(
                SQL_FIND_BY_EMAIL, new MapSqlParameterSource("email", email), USER_ROW_MAPPER);
        return matchedUsersByEmail.stream().findFirst();
    }

    public Optional<User> findByPhone(String phone) {
        List<User> matchedUsersByPhone = namedJdbc.query(
                SQL_FIND_BY_PHONE, new MapSqlParameterSource("phone", phone), USER_ROW_MAPPER);
        return matchedUsersByPhone.stream().findFirst();
    }
}
