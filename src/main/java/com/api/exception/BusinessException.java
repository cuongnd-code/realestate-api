package com.api.exception;

/** Exception nghiệp vụ duy nhất; message được dịch ở GlobalExceptionHandler. */
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final transient Object[] args;

    public BusinessException(ErrorCode errorCode, Object... args) {
        super(errorCode.name());
        this.errorCode = errorCode;
        this.args = args;
    }

    public ErrorCode getErrorCode() { return errorCode; }
    public Object[] getArgs() { return args; }
}
