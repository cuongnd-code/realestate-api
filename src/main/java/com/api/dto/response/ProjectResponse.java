package com.api.dto.response;

import java.time.Instant;

public record ProjectResponse(
        Long id,
        String name,
        String slug,
        String thumbnailUrl,
        String developer,
        String area,
        String projectType,
        String statusCode,
        boolean hot,
        String shortDescription,
        Instant createdAt
) {}
