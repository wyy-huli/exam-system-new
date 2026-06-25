package com.exam.dto;

import java.util.List;

public class PaperDTO {
    private String paperCode;
    private Long examineeId;
    private String examineeName;
    private String examineeNumber;
    private Integer timeLimit;
    private Integer timeUsed;
    private List<QuestionDTO> questions;

    // 构造方法
    public PaperDTO() {}

    // Getter 和 Setter 方法
    public String getPaperCode() { return paperCode; }
    public void setPaperCode(String paperCode) { this.paperCode = paperCode; }

    public Long getExamineeId() { return examineeId; }
    public void setExamineeId(Long examineeId) { this.examineeId = examineeId; }

    public String getExamineeName() { return examineeName; }
    public void setExamineeName(String examineeName) { this.examineeName = examineeName; }

    public String getExamineeNumber() { return examineeNumber; }
    public void setExamineeNumber(String examineeNumber) { this.examineeNumber = examineeNumber; }

    public Integer getTimeLimit() { return timeLimit; }
    public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }

    public Integer getTimeUsed() { return timeUsed; }
    public void setTimeUsed(Integer timeUsed) { this.timeUsed = timeUsed; }

    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) { this.questions = questions; }
}