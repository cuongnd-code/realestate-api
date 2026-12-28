package com.api.controller;

import com.api.config.Messages;
import com.api.dto.request.LoginRequest;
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

/** API đăng nhập bằng Email hoặc số điện thoại. */
@Tag(name = "Authentication", description = "Đăng nhập bằng Email/SĐT")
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
     * @return {@link ResponseEntity} với status {@code 200} (thành công), {@code 401} (sai tài khoản/mật khẩu),
     *         hoặc {@code 403} (chưa xác thực OTP qua email, kèm {@code email} trong {@code errors})
     */
    @Operation(summary = "Đăng nhập", description = "Đăng nhập bằng Email/SĐT và mật khẩu. Nếu tài khoản chưa xác thực email sẽ trả 403 ACCOUNT_NOT_VERIFIED kèm email.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đăng nhập thành công"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Sai tài khoản hoặc mật khẩu"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Tài khoản chưa xác thực OTP qua email")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        ServiceResult<AuthResponse> loginResult = authService.login(loginRequest);
        if (loginResult.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.ok(loginResult.data(), messages.get("success.login")));
        }
        ErrorCode loginErrorCode = loginResult.errorCode();
        return ResponseEntity.status(loginErrorCode.getStatus())
                .body(ApiResponse.error(
                        loginErrorCode.getStatus().value(),
                        loginErrorCode.name(),
                        messages.get(loginErrorCode.getMessageKey()),
                        loginResult.errorDetails()));
    }
}
