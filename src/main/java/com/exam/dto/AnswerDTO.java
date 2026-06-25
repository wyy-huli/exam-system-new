package com.exam.dto;

import javax.validation.constraints.NotNull;

public class AnswerDTO {

    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    private Long paperId;

    private String paperCode;  // 新增字段，支持通过试卷代码保存

    private String answer;

    private Integer timeUsed;

    private Integer questionType;  // 新增字段，题目类型

    // 构造方法
    public AnswerDTO() {}

    public AnswerDTO(Long questionId, Long paperId, String answer) {
        this.questionId = questionId;
        this.paperId = paperId;
        this.answer = answer;
    }

    // Getter 和 Setter 方法
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Long getPaperId() { return paperId; }
    public void setPaperId(Long paperId) { this.paperId = paperId; }

    public String getPaperCode() { return paperCode; }
    public void setPaperCode(String paperCode) { this.paperCode = paperCode; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Integer getTimeUsed() { return timeUsed; }
    public void setTimeUsed(Integer timeUsed) { this.timeUsed = timeUsed; }

    public Integer getQuestionType() { return questionType; }
    public void setQuestionType(Integer questionType) { this.questionType = questionType; }

    @Override
    public String toString() {
        return "AnswerDTO{" +
                "questionId=" + questionId +
                ", paperId=" + paperId +
                ", paperCode='" + paperCode + '\'' +
                ", answer='" + answer + '\'' +
                ", timeUsed=" + timeUsed +
                ", questionType=" + questionType +
                '}';
    }
}