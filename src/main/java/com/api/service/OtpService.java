package com.api.service;

import java.util.Optional;

/** Quản lý lưu trữ mã OTP tạm thời (kèm số lần nhập sai và thời gian hết hạn). */
public interface OtpService {

    /**
     * Dữ liệu OTP đang lưu.
     *
     * @param hash     mã OTP đã băm bằng BCrypt
     * @param attempts số lần người dùng đã nhập sai
     */
    record OtpData(String hash, int attempts) {}

    /**
     * Lưu mã OTP đã băm cho email, đặt lại số lần nhập sai về 0 và gán thời gian hết hạn (TTL).
     *
     * @param email   địa chỉ email đã chuẩn hóa chữ thường
     * @param otpHash mã OTP đã băm bằng BCrypt
     */
    void save(String email, String otpHash);

    /**
     * Lấy dữ liệu OTP hiện tại theo email.
     *
     * @param email địa chỉ email cần tra cứu
     * @return {@link Optional} chứa {@link OtpData}, hoặc rỗng nếu chưa có / đã hết hạn
     */
    Optional<OtpData> get(String email);

    /**
     * Tăng số lần nhập sai OTP thêm 1.
     *
     * @param email địa chỉ email nhập sai OTP
     */
    void incrementAttempts(String email);

    /**
     * Xóa OTP khỏi bộ nhớ tạm sau khi xác thực thành công.
     *
     * @param email địa chỉ email cần xóa OTP
     */
    void delete(String email);
}
