package com.api.service;

/** Gửi email thông báo cho người dùng. */
public interface EmailService {

    /**
     * Gửi mã OTP xác thực tới email người dùng.
     *
     * @param to  địa chỉ email người nhận
     * @param otp mã OTP 6 chữ số dạng văn bản để người dùng nhập
     */
    void sendOtp(String to, String otp);
}
