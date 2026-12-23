package com.api.dto.response;

import java.time.Instant;

public record NewsResponse(
        Long id,
        String title,
        String slug,
        String thumbnailUrl,
        String shortDescription,
        Instant createdAt
) {}
