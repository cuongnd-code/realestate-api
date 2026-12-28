package com.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private String code;
    private String message;
    private T data;
    private Object errors;
    private Instant timestamp = Instant.now();

    public static <T> ApiResponse<T> ok(T data, String message) {
        ApiResponse<T> apiResponse = new ApiResponse<>();
        apiResponse.success = true;
        apiResponse.message = message;
        apiResponse.data = data;
        return apiResponse;
    }

    /** code = mã lỗi ổn định cho frontend (vd BAD_CREDENTIALS), message = văn bản đã dịch. */
    public static <T> ApiResponse<T> error(String code, String message, Object errors) {
        ApiResponse<T> apiResponse = new ApiResponse<>();
        apiResponse.success = false;
        apiResponse.code = code;
        apiResponse.message = message;
        apiResponse.errors = errors;
        return apiResponse;
    }

    public boolean isSuccess() { return success; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public Object getErrors() { return errors; }
    public Instant getTimestamp() { return timestamp; }
}
