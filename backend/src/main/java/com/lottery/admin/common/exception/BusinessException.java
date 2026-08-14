package com.lottery.admin.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
    private final ErrorCode code;
    private final HttpStatus status;

    public BusinessException(ErrorCode code, String message) {
        this(code, message, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(ErrorCode code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public ErrorCode getCode() { return code; }
    public HttpStatus getStatus() { return status; }
}
