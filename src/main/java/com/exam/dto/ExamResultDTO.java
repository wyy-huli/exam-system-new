package com.exam.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExamResultDTO {
    private String paperCode;
    private String examineeName;
    private String examineeNumber;
    private BigDecimal totalScore;
    private BigDecimal obtainedScore;
    private Integer timeUsed;
    private Integer timeLimit;
    private String submitTime;
    private List<QuestionResultDTO> questionResults;

    // 构造方法
    public ExamResultDTO() {}

    // Getter 和 Setter 方法
    public String getPaperCode() { return paperCode; }
    public void setPaperCode(String paperCode) { this.paperCode = paperCode; }

    public String getExamineeName() { return examineeName; }
    public void setExamineeName(String examineeName) { this.examineeName = examineeName; }

    public String getExamineeNumber() { return examineeNumber; }
    public void setExamineeNumber(String examineeNumber) { this.examineeNumber = examineeNumber; }

    public BigDecimal getTotalScore() { return totalScore; }
    public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }

    public BigDecimal getObtainedScore() { return obtainedScore; }
    public void setObtainedScore(BigDecimal obtainedScore) { this.obtainedScore = obtainedScore; }

    public Integer getTimeUsed() { return timeUsed; }
    public void setTimeUsed(Integer timeUsed) { this.timeUsed = timeUsed; }

    public Integer getTimeLimit() { return timeLimit; }
    public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }

    public String getSubmitTime() { return submitTime; }
    public void setSubmitTime(String submitTime) { this.submitTime = submitTime; }

    public List<QuestionResultDTO> getQuestionResults() { return questionResults; }
    public void setQuestionResults(List<QuestionResultDTO> questionResults) { this.questionResults = questionResults; }
}