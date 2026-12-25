package com.api.controller;

import com.api.config.Messages;
import com.api.dto.request.*;
import com.api.dto.response.ApiResponse;
import com.api.dto.response.AuthResponse;
import com.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** API xác thực: đăng nhập, xác thực OTP và gửi lại OTP. */
@Tag(name = "Authentication", description = "Đăng nhập bằng Email/SĐT và xác thực OTP")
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
     * @return {@link ResponseEntity} chứa {@link AuthResponse} (JWT token) khi đăng nhập thành công
     */
    @Operation(summary = "Đăng nhập", description = "Đăng nhập bằng Email/SĐT và mật khẩu. Nếu tài khoản chưa xác thực email sẽ trả lỗi 403 ACCOUNT_NOT_VERIFIED.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(req), messages.get("success.login")));
    }

    /**
     * Xác thực mã OTP 6 chữ số gửi qua email.
     *
     * @param req body gồm {@code email} và mã {@code otp}
     * @return {@link ResponseEntity} chứa {@link AuthResponse} (JWT token) sau khi kích hoạt tài khoản
     */
    @Operation(summary = "Xác thực OTP", description = "Xác thực mã OTP 6 chữ số gửi qua email để kích hoạt tài khoản và nhận JWT.")
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(authService.verifyOtp(req), messages.get("success.verify")));
    }

    /**
     * Yêu cầu gửi lại mã OTP mới qua email.
     *
     * @param req body chứa {@code email} cần gửi lại OTP
     * @return {@link ResponseEntity} thông báo đã xử lý yêu cầu
     */
    @Operation(summary = "Lấy lại OTP", description = "Gửi mã OTP mới qua email cho tài khoản chưa xác thực.")
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Void>> resendOtp(@Valid @RequestBody ResendOtpRequest req) {
        authService.resendOtp(req);
        return ResponseEntity.ok(ApiResponse.ok(null, messages.get("success.resend-otp")));
    }
}
