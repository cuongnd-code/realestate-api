package com.api.service;

import com.api.dto.request.*;
import com.api.dto.response.AuthResponse;

/** Xử lý nghiệp vụ đăng nhập và xác thực OTP qua email. */
public interface AuthService {

    /**
     * Đăng nhập bằng email hoặc số điện thoại và mật khẩu.
     * Nếu tài khoản chưa xác thực email, hệ thống tự sinh OTP mới, gửi qua email
     * và ném lỗi {@code ACCOUNT_NOT_VERIFIED}.
     *
     * @param req thông tin đăng nhập gồm {@code identifier} (email hoặc SĐT), {@code password} và {@code rememberMe}
     * @return {@link AuthResponse} chứa JWT {@code accessToken}, {@code tokenType} và thời hạn {@code expiresInSeconds}
     * @throws com.api.exception.BusinessException {@code BAD_CREDENTIALS} nếu sai tài khoản/mật khẩu,
     *                                             hoặc {@code ACCOUNT_NOT_VERIFIED} nếu chưa xác thực email
     */
    AuthResponse login(LoginRequest req);

    /**
     * Xác thực mã OTP 6 chữ số đã gửi qua email để kích hoạt tài khoản.
     *
     * @param req gồm {@code email} tài khoản và mã {@code otp} 6 chữ số
     * @return {@link AuthResponse} chứa JWT đăng nhập sau khi xác thực thành công
     * @throws com.api.exception.BusinessException nếu email không hợp lệ, đã xác thực, OTP hết hạn,
     *                                             nhập sai quá số lần cho phép hoặc sai mã OTP
     */
    AuthResponse verifyOtp(VerifyOtpRequest req);

    /**
     * Gửi lại mã OTP mới cho tài khoản chưa xác thực (không tiết lộ email có tồn tại hay không).
     *
     * @param req chứa {@code email} cần nhận lại mã OTP
     */
    void resendOtp(ResendOtpRequest req);
}
