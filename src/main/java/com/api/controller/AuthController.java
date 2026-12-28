package com.api.controller;

import com.api.config.Messages;
import com.api.dto.request.*;
import com.api.dto.response.ApiResponse;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.ServiceResult;
import com.api.exception.ErrorCode;
import com.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
     * @return {@link ResponseEntity} với status {@code 200} (thành công), {@code 401} (sai tài khoản/mật khẩu),
     *         hoặc {@code 403} (chưa xác thực OTP qua email)
     */
    @Operation(summary = "Đăng nhập", description = "Đăng nhập bằng Email/SĐT và mật khẩu. Nếu tài khoản chưa xác thực email sẽ trả 403 ACCOUNT_NOT_VERIFIED.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đăng nhập thành công"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Sai tài khoản hoặc mật khẩu"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Tài khoản chưa xác thực OTP qua email")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        return toResponse(authService.login(req), "success.login");
    }

    /**
     * Xác thực mã OTP 6 chữ số gửi qua email.
     *
     * @param req body gồm {@code email} và mã {@code otp}
     * @return {@link ResponseEntity} với status {@code 200} (thành công) hoặc {@code 400} (OTP không hợp lệ/hết hạn/sai)
     */
    @Operation(summary = "Xác thực OTP", description = "Xác thực mã OTP 6 chữ số gửi qua email để kích hoạt tài khoản và nhận JWT.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Xác thực thành công"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "OTP không hợp lệ, đã hết hạn hoặc nhập sai quá số lần")
    })
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return toResponse(authService.verifyOtp(req), "success.verify");
    }

    /**
     * Yêu cầu gửi lại mã OTP mới qua email.
     *
     * @param req body chứa {@code email} cần gửi lại OTP
     * @return {@link ResponseEntity} với status {@code 200}
     */
    @Operation(summary = "Lấy lại OTP", description = "Gửi mã OTP mới qua email cho tài khoản chưa xác thực.")
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Void>> resendOtp(@Valid @RequestBody ResendOtpRequest req) {
        authService.resendOtp(req);
        return ResponseEntity.ok(ApiResponse.ok(null, messages.get("success.resend-otp")));
    }

    private <T> ResponseEntity<ApiResponse<T>> toResponse(ServiceResult<T> result, String successMessageKey) {
        if (result.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.ok(result.data(), messages.get(successMessageKey)));
        }
        ErrorCode err = result.errorCode();
        return ResponseEntity.status(err.getStatus())
                .body(ApiResponse.error(err.getStatus().value(), err.name(), messages.get(err.getMessageKey()), null));
    }
}
