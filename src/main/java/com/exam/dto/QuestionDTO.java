package com.exam.dto;

import java.math.BigDecimal;
import java.util.List;

public class QuestionDTO {
    private Long id;
    private Long paperId;
    private Long questionId;
    private Integer questionType;
    private String content;
    private List<String> options;
    private String candidateAnswer;
    private BigDecimal score;
    private Integer questionOrder;
    private Integer isAnswered;

    // 构造方法
    public QuestionDTO() {}

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPaperId() {
        return paperId;
    }

    public void setPaperId(Long paperId) {
        this.paperId = paperId;
    }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Integer getQuestionType() { return questionType; }
    public void setQuestionType(Integer questionType) { this.questionType = questionType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public String getCandidateAnswer() { return candidateAnswer; }
    public void setCandidateAnswer(String candidateAnswer) { this.candidateAnswer = candidateAnswer; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public Integer getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(Integer questionOrder) { this.questionOrder = questionOrder; }

    public Integer getIsAnswered() { return isAnswered; }
    public void setIsAnswered(Integer isAnswered) { this.isAnswered = isAnswered; }
}