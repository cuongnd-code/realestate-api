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

/** Xử lý tập trung lỗi nghiệp vụ ({@link BusinessException}), lỗi validate (@Valid) và ngoại lệ hệ thống (500). */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final Messages messages;

    public GlobalExceptionHandler(Messages messages) { this.messages = messages; }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<BaseResponse<Void>> handleBusinessException(BusinessException businessException) {
        return ResponseEntity.status(businessException.getStatus())
                .body(BaseResponse.error(messages.get(businessException.getMessageKey()), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<BaseResponse<Void>> handleValidationException(MethodArgumentNotValidException validationException) {
        Map<String, String> fieldValidationErrors = new LinkedHashMap<>();
        validationException.getBindingResult().getFieldErrors()
                .forEach(fieldError -> fieldValidationErrors.put(fieldError.getField(), fieldError.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(BaseResponse.error(messages.get("error.validation"), fieldValidationErrors));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<BaseResponse<Void>> handleUnexpectedException(Exception unexpectedException) {
        log.error("Unhandled exception", unexpectedException);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(BaseResponse.error(messages.get("error.internal"), null));
    }
}
