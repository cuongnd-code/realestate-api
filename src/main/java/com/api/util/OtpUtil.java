package com.api.util;

import java.security.SecureRandom;

/** Tiện ích sinh mã OTP số ngẫu nhiên an toàn. */
public final class OtpUtil {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private OtpUtil() {}

    /**
     * Sinh mã OTP gồm {@code otpLength} chữ số (có đệm số 0 ở đầu).
     *
     * @param otpLength số lượng chữ số của mã OTP (vd: 6)
     * @return chuỗi OTP gồm đúng {@code otpLength} chữ số
     */
    public static String generateNumericOtp(int otpLength) {
        StringBuilder otpBuilder = new StringBuilder(otpLength);
        for (int index = 0; index < otpLength; index++) {
            otpBuilder.append(SECURE_RANDOM.nextInt(10));
        }
        return otpBuilder.toString();
    }
}
