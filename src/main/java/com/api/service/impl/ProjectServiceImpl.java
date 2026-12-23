package com.api.service.impl;

import com.api.dto.response.PageResponse;
import com.api.dto.response.ProjectResponse;
import com.api.mapper.ProjectMapper;
import com.api.repository.ProjectRepository;
import com.api.service.ProjectService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper mapper;
    private final int defaultSize;
    private final int maxSize;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectMapper mapper,
                              @Value("${app.pagination.project-default-size}") int defaultSize,
                              @Value("${app.pagination.project-max-size}") int maxSize) {
        this.projectRepository = projectRepository;
        this.mapper = mapper;
        this.defaultSize = defaultSize;
        this.maxSize = maxSize;
    }

    @Override
    public PageResponse<ProjectResponse> search(String name, String developer, String area,
                                                String projectType, String statusCode, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0) ? defaultSize : Math.min(size, maxSize);
        int offset = safePage * safeSize;

        String cleanName = trimOrNull(name);
        String cleanDev = trimOrNull(developer);
        String cleanArea = trimOrNull(area);
        String cleanType = trimOrNull(projectType);
        String cleanStatus = trimOrNull(statusCode);

        List<ProjectResponse> items = projectRepository
                .search(cleanName, cleanDev, cleanArea, cleanType, cleanStatus, safeSize, offset)
                .stream().map(mapper::toResponse).toList();
        long total = projectRepository.count(cleanName, cleanDev, cleanArea, cleanType, cleanStatus);
        return PageResponse.of(items, safePage, safeSize, total);
    }

    @Override
    public List<ProjectResponse> findAllHot() {
        return projectRepository.findAllHot().stream().map(mapper::toResponse).toList();
    }

    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
