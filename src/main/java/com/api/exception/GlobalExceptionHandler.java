package com.api.exception;

import com.api.config.Messages;
import com.api.dto.response.BaseResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Chỉ xử lý lỗi validate đầu vào (@Valid) và các ngoại lệ hệ thống bất thường (500). */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final Messages messages;

    public GlobalExceptionHandler(Messages messages) { this.messages = messages; }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<BaseResponse<Void>> handleValidationException(MethodArgumentNotValidException validationException) {
        Map<String, String> fieldValidationErrors = new LinkedHashMap<>();
        validationException.getBindingResult().getFieldErrors()
                .forEach(fieldError -> fieldValidationErrors.put(fieldError.getField(), fieldError.getDefaultMessage()));
        ErrorCode validationErrorCode = ErrorCode.VALIDATION_FAILED;
        return ResponseEntity.status(validationErrorCode.getStatus())
                .body(BaseResponse.error(
                        validationErrorCode.name(),
                        messages.get(validationErrorCode.getMessageKey()),
                        fieldValidationErrors));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<BaseResponse<Void>> handleUnexpectedException(Exception unexpectedException) {
        log.error("Unhandled exception", unexpectedException);
        ErrorCode internalErrorCode = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(internalErrorCode.getStatus())
                .body(BaseResponse.error(
                        internalErrorCode.name(),
                        messages.get(internalErrorCode.getMessageKey()),
                        null));
    }
}
