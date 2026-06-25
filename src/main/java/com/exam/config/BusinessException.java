package com.exam.config;

public class BusinessException extends RuntimeException {

    private String code;
    private String message;

    public BusinessException(String message) {
        super(message);
        this.message = message;
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }

    // Getter 和 Setter 方法
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    @Override
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}