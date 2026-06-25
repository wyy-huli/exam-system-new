package com.exam.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class LoginDTO {

    @NotBlank(message = "考生姓名不能为空")
    @Size(max = 50, message = "考生姓名长度不能超过50个字符")
    private String name;

    @NotBlank(message = "考生编号不能为空")
    @Size(max = 20, message = "考生编号长度不能超过20个字符")
    private String examineeNumber;

    // 构造方法
    public LoginDTO() {
    }

    public LoginDTO(String name, String examineeNumber) {
        this.name = name;
        this.examineeNumber = examineeNumber;
    }

    // Getter 和 Setter 方法
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExamineeNumber() {
        return examineeNumber;
    }

    public void setExamineeNumber(String examineeNumber) {
        this.examineeNumber = examineeNumber;
    }

    @Override
    public String toString() {
        return "LoginDTO{" +
                "name='" + name + '\'' +
                ", examineeNumber='" + examineeNumber + '\'' +
                '}';
    }
}