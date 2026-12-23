package com.api.service.impl;

import com.api.dto.response.NewsResponse;
import com.api.mapper.ProjectMapper;
import com.api.repository.NewsRepository;
import com.api.service.NewsService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NewsServiceImpl implements NewsService {
    private final NewsRepository newsRepository;
    private final ProjectMapper mapper;
    private final int defaultLimit;
    private final int maxLimit;

    public NewsServiceImpl(NewsRepository newsRepository,
                           ProjectMapper mapper,
                           @Value("${app.pagination.news-default-limit}") int defaultLimit,
                           @Value("${app.pagination.news-max-limit}") int maxLimit) {
        this.newsRepository = newsRepository;
        this.mapper = mapper;
        this.defaultLimit = defaultLimit;
        this.maxLimit = maxLimit;
    }

    @Override
    public List<NewsResponse> findLatest(int limit) {
        int safeLimit = (limit <= 0) ? defaultLimit : Math.min(limit, maxLimit);
        return newsRepository.findLatest(safeLimit).stream().map(mapper::toNewsResponse).toList();
    }
}
