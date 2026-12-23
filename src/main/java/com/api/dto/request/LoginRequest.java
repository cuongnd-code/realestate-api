package com.api.dto.request;

import jakarta.validation.constraints.NotBlank;

/** identifier = email hoặc số điện thoại. rememberMe = "Đăng nhập tự động". */
public record LoginRequest(
        @NotBlank(message = "{validation.required}") String identifier,
        @NotBlank(message = "{validation.required}") String password,
        boolean rememberMe) {}
