package com.api.dto.response;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds) {}
