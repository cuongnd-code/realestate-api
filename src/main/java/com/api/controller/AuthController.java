package com.api.controller;

import com.api.config.Messages;
import com.api.dto.request.*;
import com.api.dto.response.ApiResponse;
import com.api.dto.response.AuthResponse;
import com.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** API xác thực: đăng nhập, xác thực OTP và gửi lại OTP. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final Messages messages;

    public AuthController(AuthService authService, Messages messages) {
        this.authService = authService;
        this.messages = messages;
    }

    /**
     * Đăng nhập bằng email hoặc số điện thoại.
     *
     * @param req body gồm {@code identifier}, {@code password}, {@code rememberMe}
     * @return {@link ApiResponse} chứa {@link AuthResponse} (JWT token) khi đăng nhập thành công
     */
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(authService.login(req), messages.get("success.login"));
    }

    /**
     * Xác thực mã OTP 6 chữ số gửi qua email.
     *
     * @param req body gồm {@code email} và mã {@code otp}
     * @return {@link ApiResponse} chứa {@link AuthResponse} (JWT token) sau khi kích hoạt tài khoản
     */
    @PostMapping("/verify-otp")
    public ApiResponse<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return ApiResponse.ok(authService.verifyOtp(req), messages.get("success.verify"));
    }

    /**
     * Yêu cầu gửi lại mã OTP mới qua email.
     *
     * @param req body chứa {@code email} cần gửi lại OTP
     * @return {@link ApiResponse} thông báo đã xử lý yêu cầu
     */
    @PostMapping("/resend-otp")
    public ApiResponse<Void> resendOtp(@Valid @RequestBody ResendOtpRequest req) {
        authService.resendOtp(req);
        return ApiResponse.ok(null, messages.get("success.resend-otp"));
    }
}
