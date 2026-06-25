package com.exam.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class QuestionTypeService {

    private static final Map<Integer, String> QUESTION_TYPE_MAP = new HashMap<>();

    static {
        QUESTION_TYPE_MAP.put(1, "单选题");
        QUESTION_TYPE_MAP.put(2, "多选题");
        QUESTION_TYPE_MAP.put(3, "判断题");
        QUESTION_TYPE_MAP.put(4, "填空题");
        QUESTION_TYPE_MAP.put(5, "简答题");
    }

    /**
     * 根据题型代码获取题型名称
     */
    public String getTypeName(Integer questionType) {
        if (questionType == null) {
            return "未知题型";
        }
        return QUESTION_TYPE_MAP.getOrDefault(questionType, "未知题型");
    }

    /**
     * 获取所有题型映射
     */
    public Map<Integer, String> getAllQuestionTypes() {
        return new HashMap<>(QUESTION_TYPE_MAP);
    }
}