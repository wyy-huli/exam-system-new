package com.exam.config;

import com.exam.dto.ResultDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.View;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoHandlerFoundException e, HttpServletRequest request, Model model) {
        logger.warn("404错误: {}", request.getRequestURI());

        Map<String, Object> errorInfo = new HashMap<>();
        errorInfo.put("status", 404);
        errorInfo.put("message", "请求的页面不存在");
        errorInfo.put("path", request.getRequestURI());
        errorInfo.put("timestamp", System.currentTimeMillis());

        model.addAttribute("error", errorInfo);

        if (isAjaxRequest(request)) {
            return "jsonView";
        }
        return "error/404";
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException e, HttpServletRequest request, Model model) {
        logger.error("业务异常: {}", e.getMessage(), e);

        Map<String, Object> errorInfo = new HashMap<>();
        errorInfo.put("status", 400);
        errorInfo.put("message", e.getMessage());
        errorInfo.put("path", request.getRequestURI());
        errorInfo.put("timestamp", System.currentTimeMillis());

        model.addAttribute("error", errorInfo);

        if (isAjaxRequest(request)) {
            return "jsonView";
        }
        return "error/400";
    }


    /**
     * 处理所有异常
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, HttpServletRequest request, Model model) {
        logger.error("系统异常: {}", e.getMessage(), e);

        Map<String, Object> errorInfo = new HashMap<>();
        errorInfo.put("status", 500);
        errorInfo.put("message", "系统繁忙，请稍后重试");
        errorInfo.put("path", request.getRequestURI());
        errorInfo.put("timestamp", System.currentTimeMillis());

        // 开发环境显示详细错误信息
        if (isDevelopment()) {
            errorInfo.put("detail", e.getMessage());
        }

        model.addAttribute("error", errorInfo);

        if (isAjaxRequest(request)) {
            return "jsonView";
        }

        return "error/500";
    }

    /**
     * 判断是否为AJAX请求
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        return "XMLHttpRequest".equals(request.getHeader("X-Requested-With")) ||
                request.getHeader("Accept") != null &&
                        request.getHeader("Accept").contains("application/json");
    }

    /**
     * 判断是否为开发环境
     */
    private boolean isDevelopment() {
        String env = System.getProperty("spring.profiles.active");
        return env != null && env.contains("dev");
    }

    /**
     * 获取堆栈信息
     */
    private String getStackTrace(Exception e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * JSON视图解析器
     */
    @Bean
    public View jsonView() {
        return new View() {
            @Override
            public void render(Map<String, ?> model, HttpServletRequest request, HttpServletResponse response)
                    throws Exception {
                response.setContentType("application/json;charset=UTF-8");
                response.setCharacterEncoding("UTF-8");

                Map<String, Object> result = new HashMap<>();
                result.put("success", false);

                if (model.containsKey("error")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> error = (Map<String, Object>) model.get("error");
                    result.put("message", error.get("message"));
                    result.put("code", error.get("status"));
                } else {
                    result.put("message", "系统错误");
                    result.put("code", 500);
                }

                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.writeValue(response.getWriter(), result);
            }

            @Override
            public String getContentType() {
                return "application/json";
            }
        };
    }

    /**
     * 处理请求方法不支持的异常
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ResultDTO handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        String requestUri = request.getRequestURI();
        String method = request.getMethod();
        String supportedMethods = ex.getSupportedHttpMethods() != null ?
                ex.getSupportedHttpMethods().toString() : "未知";

        logger.warn("请求方法不支持: URI={}, 方法={}, 支持的方法={}",
                requestUri, method, supportedMethods);

        return ResultDTO.error("请求方法不支持: " + method + ", 请使用 " + supportedMethods + " 方法");
    }
}