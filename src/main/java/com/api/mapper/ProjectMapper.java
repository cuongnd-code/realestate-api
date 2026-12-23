package com.api.mapper;

import com.api.dto.response.NewsResponse;
import com.api.dto.response.ProjectResponse;
import com.api.entity.News;
import com.api.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {
    public ProjectResponse toResponse(Project p) {
        return new ProjectResponse(
                p.getId(), p.getName(), p.getSlug(), p.getThumbnailUrl(),
                p.getDeveloper(), p.getArea(), p.getProjectType(), p.getStatusCode(),
                p.isHot(), p.getShortDescription(), p.getCreatedAt()
        );
    }

    public NewsResponse toNewsResponse(News n) {
        return new NewsResponse(
                n.getId(), n.getTitle(), n.getSlug(), n.getThumbnailUrl(),
                n.getShortDescription(), n.getCreatedAt()
        );
    }
}
