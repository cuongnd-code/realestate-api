package com.api.controller;

import com.api.config.Messages;
import com.api.dto.request.LoginRequest;
import com.api.dto.request.ResendOtpRequest;
import com.api.dto.request.VerifyOtpRequest;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.BaseResponse;
import com.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** API xác thực: đăng nhập bằng Email/SĐT, xác thực OTP và gửi lại OTP. */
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
     * @param loginRequest dữ liệu đăng nhập từ client gồm {@code identifier}, {@code password}, {@code rememberMe}
     * @return {@link ResponseEntity} chứa {@link AuthResponse} (JWT nếu đã xác thực, hoặc {@code requiresOtpVerification = true} kèm {@code email})
     */
    @Operation(summary = "Đăng nhập", description = "Nếu tài khoản chưa xác thực email sẽ trả 200 với requiresOtpVerification=true kèm email.")
    @ApiResponse(responseCode = "401", description = "Sai tài khoản hoặc mật khẩu")
    @PostMapping("/login")
    public ResponseEntity<BaseResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse authResponse = authService.login(loginRequest);
        String responseMessageKey = authResponse.requiresOtpVerification()
                ? "error.auth.not-verified"
                : "success.login";
        return ResponseEntity.status(HttpStatus.OK)
                .body(BaseResponse.ok(authResponse, messages.get(responseMessageKey)));
    }

    /**
     * Xác thực mã OTP 6 chữ số gửi qua email.
     *
     * @param verifyOtpRequest body gồm {@code email} và mã {@code otp} 6 chữ số
     * @return {@link ResponseEntity} chứa {@link AuthResponse} (JWT token) sau khi kích hoạt tài khoản
     */
    @Operation(summary = "Xác thực OTP")
    @PostMapping("/verify-otp")
    public ResponseEntity<BaseResponse<AuthResponse>> verifyOtp(@Valid @RequestBody VerifyOtpRequest verifyOtpRequest) {
        AuthResponse authResponse = authService.verifyOtp(verifyOtpRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(BaseResponse.ok(authResponse, messages.get("success.verify")));
    }

    /**
     * Yêu cầu gửi lại mã OTP mới qua email.
     *
     * @param resendOtpRequest body chứa {@code email} cần nhận lại mã OTP
     * @return {@link ResponseEntity} thông báo đã xử lý yêu cầu
     */
    @Operation(summary = "Lấy lại OTP")
    @PostMapping("/resend-otp")
    public ResponseEntity<BaseResponse<Void>> resendOtp(@Valid @RequestBody ResendOtpRequest resendOtpRequest) {
        authService.resendOtp(resendOtpRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(BaseResponse.ok(null, messages.get("success.resend-otp")));
    }
}
