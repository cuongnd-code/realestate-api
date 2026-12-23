package com.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import org.springframework.http.HttpStatus;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private int status;
    private String code;
    private String message;
    private T data;
    private Object errors;
    private Instant timestamp = Instant.now();

    public static <T> ApiResponse<T> ok(T data, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true; r.status = HttpStatus.OK.value(); r.message = message; r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        ApiResponse<T> r = ok(data, message);
        r.status = HttpStatus.CREATED.value();
        return r;
    }

    /** code = mã lỗi ổn định cho frontend (vd BAD_CREDENTIALS), message = văn bản đã dịch. */
    public static <T> ApiResponse<T> error(int status, String code, String message, Object errors) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false; r.status = status; r.code = code; r.message = message; r.errors = errors;
        return r;
    }

    public boolean isSuccess() { return success; }
    public int getStatus() { return status; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public Object getErrors() { return errors; }
    public Instant getTimestamp() { return timestamp; }
}
