package com.api.exception;

import com.api.config.Messages;
import com.api.dto.response.ApiResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final Messages messages;

    public GlobalExceptionHandler(Messages messages) { this.messages = messages; }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> business(BusinessException e) {
        ErrorCode c = e.getErrorCode();
        return build(c, messages.get(c.getMessageKey(), e.getArgs()), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        ErrorCode c = ErrorCode.VALIDATION_FAILED;
        return build(c, messages.get(c.getMessageKey()), errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> other(Exception e) {
        log.error("Unhandled exception", e);
        ErrorCode c = ErrorCode.INTERNAL_ERROR;
        return build(c, messages.get(c.getMessageKey()), null);
    }

    private ResponseEntity<ApiResponse<Void>> build(ErrorCode c, String msg, Object errors) {
        return ResponseEntity.status(c.getStatus())
                .body(ApiResponse.error(c.getStatus().value(), c.name(), msg, errors));
    }
}
