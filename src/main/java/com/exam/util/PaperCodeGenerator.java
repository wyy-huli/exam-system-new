package com.exam.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class PaperCodeGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成试卷编号
     */
    public String generatePaperCode() {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        int randomNum = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "P" + timestamp + randomNum;
    }

    /**
     * 验证试卷编号格式
     */
    public boolean isValidPaperCode(String paperCode) {
        if (paperCode == null || paperCode.length() != 19) {
            return false;
        }

        return paperCode.startsWith("P") && paperCode.substring(1).matches("\\d{18}");
    }
}