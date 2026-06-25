package com.exam.util;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 答案格式转换工具
 * 将前端提交的数字索引转换为字母格式
 */
@Component
public class AnswerConverter {

    private static final String OPTION_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * 将数字索引答案转换为字母格式
     *
     * @param numberAnswer 数字答案（如 "0" 或 "0,1,2"）
     * @param questionType 题目类型
     * @return 字母格式答案（如 "A" 或 "A,B,C"）
     */
    public String convertToLetterAnswer(String numberAnswer, Integer questionType) {
        if (numberAnswer == null || numberAnswer.trim().isEmpty()) {
            return numberAnswer;
        }

        // 填空题和判断题不需要转换
        if (questionType == 3 || questionType == 4) {
            return numberAnswer;
        }

        // 单选题：单个数字转单个字母
        if (questionType == 1) {
            try {
                int index = Integer.parseInt(numberAnswer.trim());
                if (index >= 0 && index < OPTION_LETTERS.length()) {
                    return String.valueOf(OPTION_LETTERS.charAt(index));
                }
            } catch (NumberFormatException e) {
                // 如果已经是字母格式，直接返回
                return numberAnswer;
            }
        }

        // 多选题：逗号分隔的数字转逗号分隔的字母
        if (questionType == 2) {
            try {
                return Arrays.stream(numberAnswer.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Integer::parseInt)
                        .filter(index -> index >= 0 && index < OPTION_LETTERS.length())
                        .map(index -> String.valueOf(OPTION_LETTERS.charAt(index)))
                        .collect(Collectors.joining(""));
            } catch (NumberFormatException e) {
                // 如果已经是字母格式，直接返回
                return numberAnswer;
            }
        }

        return numberAnswer;
    }
}