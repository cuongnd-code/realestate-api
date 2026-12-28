package com.api.exception;

import org.springframework.http.HttpStatus;

/** Mỗi lỗi nghiệp vụ = 1 mã ổn định + HTTP status + key trong messages*.properties. */
public enum ErrorCode {
    BAD_CREDENTIALS(HttpStatus.UNAUTHORIZED, "error.auth.bad-credentials"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "error.auth.unauthenticated"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "error.auth.forbidden"),
    ACCOUNT_NOT_VERIFIED(HttpStatus.FORBIDDEN, "error.auth.not-verified"),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "error.validation"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "error.not-found"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "error.internal");

    private final HttpStatus status;
    private final String messageKey;

    ErrorCode(HttpStatus status, String messageKey) {
        this.status = status;
        this.messageKey = messageKey;
    }

    public HttpStatus getStatus() { return status; }
    public String getMessageKey() { return messageKey; }
}
