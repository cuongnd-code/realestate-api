package com.api.repository;

import com.api.entity.Project;
import java.util.List;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Truy cập bảng projects qua PostgreSQL Functions (chỉ đọc). */
@Repository
public class ProjectRepository {
    private final NamedParameterJdbcTemplate jdbc;

    public ProjectRepository(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }

    private static final RowMapper<Project> MAPPER = (rs, i) -> {
        Project p = new Project();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setSlug(rs.getString("slug"));
        p.setThumbnailUrl(rs.getString("thumbnail_url"));
        p.setDeveloper(rs.getString("developer"));
        p.setArea(rs.getString("area"));
        p.setProjectType(rs.getString("project_type"));
        p.setStatusCode(rs.getString("status_code"));
        p.setHot(rs.getBoolean("is_hot"));
        p.setShortDescription(rs.getString("short_description"));
        p.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        p.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());
        p.setDeleted(rs.getBoolean("deleted"));
        return p;
    };

    public List<Project> search(String name, String developer, String area,
                                String projectType, String statusCode, int limit, int offset) {
        var params = filterParams(name, developer, area, projectType, statusCode)
                .addValue("limit", limit)
                .addValue("offset", offset);
        return jdbc.query(
                "SELECT * FROM fn_project_search(CAST(:name AS VARCHAR), CAST(:developer AS VARCHAR), "
                        + "CAST(:area AS VARCHAR), CAST(:type AS VARCHAR), CAST(:status AS VARCHAR), :limit, :offset)",
                params, MAPPER);
    }

    public long count(String name, String developer, String area,
                      String projectType, String statusCode) {
        var params = filterParams(name, developer, area, projectType, statusCode);
        Long total = jdbc.queryForObject(
                "SELECT fn_project_count(CAST(:name AS VARCHAR), CAST(:developer AS VARCHAR), "
                        + "CAST(:area AS VARCHAR), CAST(:type AS VARCHAR), CAST(:status AS VARCHAR))",
                params, Long.class);
        return total == null ? 0L : total;
    }

    public List<Project> findAllHot() {
        return jdbc.query("SELECT * FROM fn_project_find_hot()", MAPPER);
    }

    private static MapSqlParameterSource filterParams(String name, String developer, String area,
                                                      String projectType, String statusCode) {
        return new MapSqlParameterSource()
                .addValue("name", name)
                .addValue("developer", developer)
                .addValue("area", area)
                .addValue("type", projectType)
                .addValue("status", statusCode);
    }
}
