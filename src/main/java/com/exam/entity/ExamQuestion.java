package com.exam.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "exam_question")
public class ExamQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paper_id", nullable = false)
    private Long paperId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "question_type", nullable = false)
    private Integer questionType; // 1-单选, 2-多选, 3-填空, 4-判断

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "options", columnDefinition = "json")
    private String options;

    @Column(name = "correct_answer", columnDefinition = "TEXT")
    private String correctAnswer;

    @Column(name = "candidate_answer", columnDefinition = "TEXT")
    private String candidateAnswer;

    @Column(name = "score", precision = 3, scale = 1)
    private BigDecimal score;

    @Column(name = "obtained_score", precision = 3, scale = 1)
    private BigDecimal obtainedScore = BigDecimal.ZERO;

    @Column(name = "question_order", nullable = false)
    private Integer questionOrder;

    @Column(name = "is_answered", columnDefinition = "TINYINT default 0")
    private Integer isAnswered = 0;

    @Column(name = "is_deleted", columnDefinition = "TINYINT default 0")
    private Integer isDeleted = 0;

    @Column(name = "create_time", updatable = false)
    private java.time.LocalDateTime createTime;
    // 添加答题时间字段（单位：秒）
    @Column(name = "time_used")
    private Integer timeUsed;

    // 构造方法
    public ExamQuestion() {
        this.createTime = java.time.LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPaperId() { return paperId; }
    public void setPaperId(Long paperId) { this.paperId = paperId; }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Integer getQuestionType() { return questionType; }
    public void setQuestionType(Integer questionType) { this.questionType = questionType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getCandidateAnswer() { return candidateAnswer; }
    public void setCandidateAnswer(String candidateAnswer) { this.candidateAnswer = candidateAnswer; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getObtainedScore() { return obtainedScore; }
    public void setObtainedScore(BigDecimal obtainedScore) { this.obtainedScore = obtainedScore; }

    public Integer getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(Integer questionOrder) { this.questionOrder = questionOrder; }

    public Integer getIsAnswered() { return isAnswered; }
    public void setIsAnswered(Integer isAnswered) { this.isAnswered = isAnswered; }

    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }

    public java.time.LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }

    public Integer getTimeUsed() { return timeUsed; }
    public void setTimeUsed(Integer timeUsed) { this.timeUsed = timeUsed; }

    @Override
    public String toString() {
        return "ExamQuestion{" +
                "id=" + id +
                ", timeUsed=" + timeUsed +
                ", paperId=" + paperId +
                ", questionId=" + questionId +
                ", questionType=" + questionType +
                ", content='" + content + '\'' +
                ", options='" + options + '\'' +
                ", correctAnswer='" + correctAnswer + '\'' +
                ", candidateAnswer='" + candidateAnswer + '\'' +
                ", score=" + score +
                ", obtainedScore=" + obtainedScore +
                ", questionOrder=" + questionOrder +
                ", isAnswered=" + isAnswered +
                ", isDeleted=" + isDeleted +
                '}';
    }
}