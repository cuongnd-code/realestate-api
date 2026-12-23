package com.api.repository;

import com.api.entity.News;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Truy cập bảng news qua PostgreSQL Function (chỉ đọc). */
@Repository
public class NewsRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public NewsRepository(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }

    private static final RowMapper<News> MAPPER = (rs, i) -> {
        News n = new News();
        n.setId(rs.getLong("id"));
        n.setTitle(rs.getString("title"));
        n.setSlug(rs.getString("slug"));
        n.setThumbnailUrl(rs.getString("thumbnail_url"));
        n.setShortDescription(rs.getString("short_description"));
        n.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        n.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());
        n.setDeleted(rs.getBoolean("deleted"));
        return n;
    };

    public List<News> findLatest(int limit) {
        return jdbc.query("SELECT * FROM fn_news_latest(:limit)",
                new MapSqlParameterSource("limit", limit), MAPPER);
    }
}
