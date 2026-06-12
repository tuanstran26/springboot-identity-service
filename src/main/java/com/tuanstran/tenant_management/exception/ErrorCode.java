package com.tuanstran.tenant_management.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(500, "Uncategorized request", HttpStatus.INTERNAL_SERVER_ERROR),
    EXISTED_USER(401, "User existed", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(400, "Invalid password", HttpStatus.BAD_REQUEST),
    INVALID_USERNAME(400, "Invalid username", HttpStatus.BAD_REQUEST),
    NO_USER_FOUND(404, "Cant find username.", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(401, "Cannot authenticate user.", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(401, "You dont have permission", HttpStatus.FORBIDDEN),
    INVALID_DOB(400, "You must be at least {min}", HttpStatus.BAD_REQUEST)
    ;

    private int code;
    private String message;
    private HttpStatus httpStatusCode;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public HttpStatus getHttpStatusCode() {
        return httpStatusCode;
    }

    public void setHttpStatusCode(HttpStatus httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

}
