package com.exam.dto;

public class ResultDTO {
    private boolean success;
    private String message;
    private Object data;

    // 构造方法
    public ResultDTO() {}

    public ResultDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public ResultDTO(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // 快速创建方法
    public static ResultDTO success(String message) {
        return new ResultDTO(true, message);
    }

    public static ResultDTO success(String message, Object data) {
        return new ResultDTO(true, message, data);
    }

    public static ResultDTO error(String message) {
        return new ResultDTO(false, message);
    }

    // Getter 和 Setter 方法
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}