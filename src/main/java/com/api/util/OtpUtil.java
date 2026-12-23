package com.api.util;

import java.security.SecureRandom;

/** Tiện ích sinh mã OTP số ngẫu nhiên an toàn. */
public final class OtpUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtil() {}

    /**
     * Sinh mã OTP gồm {@code length} chữ số (có đệm số 0 ở đầu).
     *
     * @param length số lượng chữ số của mã OTP (vd: 6)
     * @return chuỗi OTP gồm đúng {@code length} chữ số
     */
    public static String generateNumericOtp(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
