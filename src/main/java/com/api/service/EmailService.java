package com.api.service;

/** Gửi email thông báo cho người dùng. */
public interface EmailService {

    /**
     * Gửi mã OTP xác thực tới email người dùng.
     *
     * @param recipientEmail địa chỉ email người nhận
     * @param otpCode        mã OTP 6 chữ số dạng văn bản để người dùng nhập
     */
    void sendOtp(String recipientEmail, String otpCode);
}
