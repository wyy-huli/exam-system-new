package com.exam.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Controller
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(ExamSubmitController.class);

    /**
     * 测试应用是否正常运行
     */
    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "应用正常运行！当前时间：" + new java.util.Date();
    }

    /**
     * 测试Thymeleaf模板
     */
    @GetMapping("/test-page")
    public String testPage() {
        return "test-page";
    }

    /**
     * 测试提交接口 - 用于调试
     */
    @PostMapping("/submit/test")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testSubmit(@RequestBody Map<String, String> request, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            String paperCode = request.get("paperCode");

            result.put("success", true);
            result.put("examineeId", examineeId);
            result.put("paperCode", paperCode);
            result.put("sessionPaperCode", session.getAttribute("paperCode"));
            result.put("message", "测试提交成功");

            logger.info("测试提交: examineeId={}, paperCode={}, sessionPaperCode={}",
                    examineeId, paperCode, session.getAttribute("paperCode"));

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("测试提交异常", e);
            result.put("success", false);
            result.put("message", "测试提交失败: " + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }
}