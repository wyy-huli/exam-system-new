package com.exam.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
public class CustomErrorController implements ErrorController {

    private static final Logger logger = LoggerFactory.getLogger(CustomErrorController.class);

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        Map<String, Object> errorInfo = new HashMap<>();
        errorInfo.put("timestamp", System.currentTimeMillis());
        errorInfo.put("path", path);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            errorInfo.put("status", statusCode);

            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                errorInfo.put("message", "页面不存在");
                logger.warn("404错误: {}", path);
                model.addAttribute("error", errorInfo);
                return "error/404";
            } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                errorInfo.put("message", "没有访问权限");
                model.addAttribute("error", errorInfo);
                return "error/403";
            }
        }

        // 默认错误处理
        errorInfo.put("status", 500);
        errorInfo.put("message", "系统错误，请稍后重试");
        model.addAttribute("error", errorInfo);

        return "error/500";
    }

    public String getErrorPath() {
        return "/error";
    }
}