package com.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Kết quả đăng nhập trả về cho client.
 * Khi {@code requiresOtpVerification = true}, chỉ trả {@code email} để frontend chuyển sang màn hình xác thực OTP.
 * Khi {@code requiresOtpVerification = false}, trả JWT token đầy đủ.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(
        boolean requiresOtpVerification,
        String email,
        String accessToken,
        String tokenType,
        Long expiresInSeconds
) {
    public static AuthResponse verified(String accessToken, String tokenType, long expiresInSeconds) {
        return new AuthResponse(false, null, accessToken, tokenType, expiresInSeconds);
    }

    public static AuthResponse otpRequired(String email) {
        return new AuthResponse(true, email, null, null, null);
    }
}
