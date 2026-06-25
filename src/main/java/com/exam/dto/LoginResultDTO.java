package com.exam.dto;

public class LoginResultDTO {
    private boolean success;
    private String message;
    private String paperCode;
    private Long examineeId;

    // 构造方法
    public LoginResultDTO() {
    }

    public LoginResultDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public LoginResultDTO(boolean success, String message, String paperCode, Long examineeId) {
        this.success = success;
        this.message = message;
        this.paperCode = paperCode;
        this.examineeId = examineeId;
    }

    // Getter 和 Setter 方法
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPaperCode() {
        return paperCode;
    }

    public void setPaperCode(String paperCode) {
        this.paperCode = paperCode;
    }

    public Long getExamineeId() {
        return examineeId;
    }

    public void setExamineeId(Long examineeId) {
        this.examineeId = examineeId;
    }

    // 快速创建成功和失败结果的方法
    public static LoginResultDTO success(String message, String paperCode, Long examineeId) {
        return new LoginResultDTO(true, message, paperCode, examineeId);
    }

    public static LoginResultDTO error(String message) {
        return new LoginResultDTO(false, message);
    }
}