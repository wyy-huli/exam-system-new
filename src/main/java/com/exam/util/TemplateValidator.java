package com.exam.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.exceptions.TemplateInputException;

@Component
public class TemplateValidator {

    private static final Logger logger = LoggerFactory.getLogger(TemplateValidator.class);

    private final TemplateEngine templateEngine;

    public TemplateValidator(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    /**
     * 验证模板语法是否正确
     */
    public boolean validateTemplate(String templateName) {
        try {
            // 创建一个空的上下文来测试模板解析
            Context context = new Context();
            templateEngine.process(templateName, context);
            logger.info("模板语法验证通过: {}", templateName);
            return true;
        } catch (TemplateInputException e) {
            logger.error("模板语法验证失败: {}, 错误: {}", templateName, e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("模板验证出现未知错误: {}, 错误: {}", templateName, e.getMessage());
            return false;
        }
    }
}