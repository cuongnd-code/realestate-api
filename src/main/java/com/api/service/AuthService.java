package com.api.service;

import com.api.dto.request.*;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.ServiceResult;

/** Xử lý nghiệp vụ đăng nhập và xác thực OTP qua email. */
public interface AuthService {

    /**
     * Đăng nhập bằng email hoặc số điện thoại và mật khẩu.
     * Nếu tài khoản chưa xác thực email, trả về {@link ServiceResult} với mã {@code ACCOUNT_NOT_VERIFIED}.
     *
     * @param req thông tin đăng nhập gồm {@code identifier} (email hoặc SĐT), {@code password} và {@code rememberMe}
     * @return {@link ServiceResult} chứa {@link AuthResponse} nếu thành công, hoặc {@code ErrorCode} tương ứng
     */
    ServiceResult<AuthResponse> login(LoginRequest req);

    /**
     * Xác thực mã OTP 6 chữ số đã gửi qua email để kích hoạt tài khoản.
     *
     * @param req gồm {@code email} tài khoản và mã {@code otp} 6 chữ số
     * @return {@link ServiceResult} chứa {@link AuthResponse} nếu thành công, hoặc {@code ErrorCode} nếu OTP không hợp lệ
     */
    ServiceResult<AuthResponse> verifyOtp(VerifyOtpRequest req);

    /**
     * Gửi lại mã OTP mới cho tài khoản chưa xác thực (không tiết lộ email có tồn tại hay không).
     *
     * @param req chứa {@code email} cần nhận lại mã OTP
     */
    void resendOtp(ResendOtpRequest req);
}
