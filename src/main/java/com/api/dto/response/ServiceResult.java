package com.api.dto.response;

import com.api.exception.ErrorCode;

/**
 * Kết quả trả về từ tầng Service cho các luồng nghiệp vụ dự đoán được,
 * tránh dùng Exception để điều khiển luồng (control flow).
 *
 * @param <T> kiểu dữ liệu khi thành công
 */
public record ServiceResult<T>(T data, ErrorCode errorCode, Object errorDetails) {

    public boolean isSuccess() {
        return errorCode == null;
    }

    public static <T> ServiceResult<T> ok(T data) {
        return new ServiceResult<>(data, null, null);
    }

    public static <T> ServiceResult<T> fail(ErrorCode errorCode) {
        return new ServiceResult<>(null, errorCode, null);
    }

    public static <T> ServiceResult<T> fail(ErrorCode errorCode, Object errorDetails) {
        return new ServiceResult<>(null, errorCode, errorDetails);
    }
}
