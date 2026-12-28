package com.api.service;

import com.api.dto.request.LoginRequest;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.ServiceResult;

/** Xử lý nghiệp vụ đăng nhập. */
public interface AuthService {

    /**
     * Đăng nhập bằng email hoặc số điện thoại và mật khẩu.
     * Nếu tài khoản chưa xác thực OTP qua email, trả về {@link ServiceResult} với mã {@code ACCOUNT_NOT_VERIFIED}
     * kèm {@code email} để frontend điều hướng sang màn hình lấy lại OTP.
     *
     * @param loginRequest thông tin đăng nhập gồm {@code identifier} (email hoặc SĐT), {@code password} và {@code rememberMe}
     * @return {@link ServiceResult} chứa {@link AuthResponse} nếu thành công, hoặc {@code ErrorCode} tương ứng
     */
    ServiceResult<AuthResponse> login(LoginRequest loginRequest);
}
