package com.api.exception;

import org.springframework.http.HttpStatus;

/** Ngoại lệ nghiệp vụ dùng thẳng {@link HttpStatus} tiêu chuẩn và key thông điệp trong messages*.properties. */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String messageKey;

    public BusinessException(HttpStatus status, String messageKey) {
        super(messageKey);
        this.status = status;
        this.messageKey = messageKey;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
