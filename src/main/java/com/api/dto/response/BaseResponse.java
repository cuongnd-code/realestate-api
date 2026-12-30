package com.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/** Format response chuẩn dùng chung cho toàn bộ API (HTTP status nằm ở ResponseEntity). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private Object errors;
    private Instant timestamp = Instant.now();

    public static <T> BaseResponse<T> ok(T data, String message) {
        BaseResponse<T> baseResponse = new BaseResponse<>();
        baseResponse.success = true;
        baseResponse.message = message;
        baseResponse.data = data;
        return baseResponse;
    }

    public static <T> BaseResponse<T> error(String message, Object errors) {
        BaseResponse<T> baseResponse = new BaseResponse<>();
        baseResponse.success = false;
        baseResponse.message = message;
        baseResponse.errors = errors;
        return baseResponse;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public Object getErrors() { return errors; }
    public Instant getTimestamp() { return timestamp; }
}
