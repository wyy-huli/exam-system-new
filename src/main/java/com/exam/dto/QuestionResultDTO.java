package com.exam.dto;

import java.math.BigDecimal;

public class QuestionResultDTO {
    private Long questionId;
    private Integer questionType;
    private String content;
    private String correctAnswer;
    private String candidateAnswer;
    private BigDecimal score;
    private BigDecimal obtainedScore;
    private Boolean isCorrect;

    // 构造方法
    public QuestionResultDTO() {}

    // Getter 和 Setter 方法
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Integer getQuestionType() { return questionType; }
    public void setQuestionType(Integer questionType) { this.questionType = questionType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getCandidateAnswer() { return candidateAnswer; }
    public void setCandidateAnswer(String candidateAnswer) { this.candidateAnswer = candidateAnswer; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getObtainedScore() { return obtainedScore; }
    public void setObtainedScore(BigDecimal obtainedScore) { this.obtainedScore = obtainedScore; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
}