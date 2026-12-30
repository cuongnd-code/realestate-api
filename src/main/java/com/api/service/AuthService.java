package com.api.service;

import com.api.dto.request.LoginRequest;
import com.api.dto.request.ResendOtpRequest;
import com.api.dto.request.VerifyOtpRequest;
import com.api.dto.response.AuthResponse;

/** Xử lý nghiệp vụ đăng nhập và xác thực OTP qua email. */
public interface AuthService {

    /**
     * Đăng nhập bằng email hoặc số điện thoại và mật khẩu.
     * Nếu tài khoản chưa xác thực email, trả về {@link AuthResponse} với {@code requiresOtpVerification = true}
     * kèm {@code email} để frontend điều hướng sang màn hình xác thực OTP.
     *
     * @param loginRequest thông tin đăng nhập gồm {@code identifier} (email hoặc SĐT), {@code password} và {@code rememberMe}
     * @return {@link AuthResponse} chứa JWT nếu đã xác thực, hoặc {@code requiresOtpVerification = true} kèm {@code email}
     * @throws com.api.exception.BusinessException {@code BAD_CREDENTIALS} nếu sai tài khoản hoặc mật khẩu
     */
    AuthResponse login(LoginRequest loginRequest);

    /**
     * Xác thực mã OTP 6 chữ số đã gửi qua email để kích hoạt tài khoản.
     *
     * @param verifyOtpRequest gồm {@code email} tài khoản và mã {@code otp} 6 chữ số
     * @return {@link AuthResponse} chứa JWT đăng nhập sau khi kích hoạt thành công
     * @throws com.api.exception.BusinessException nếu email không hợp lệ, đã xác thực, OTP hết hạn,
     *                                             nhập sai quá số lần cho phép hoặc sai mã OTP
     */
    AuthResponse verifyOtp(VerifyOtpRequest verifyOtpRequest);

    /**
     * Gửi lại mã OTP mới qua email cho tài khoản chưa xác thực (không tiết lộ email có tồn tại hay không).
     *
     * @param resendOtpRequest chứa {@code email} cần nhận lại mã OTP
     */
    void resendOtp(ResendOtpRequest resendOtpRequest);
}
