package com.exam.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "question_bank")
public class QuestionBank {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_type", nullable = false)
    private Integer questionType; // 1-单选, 2-多选, 3-填空, 4-判断

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "options", columnDefinition = "json")
    private String options;

    @Column(name = "answer", columnDefinition = "TEXT", nullable = false)
    private String answer;

    @Column(name = "score", precision = 3, scale = 1, nullable = false)
    private BigDecimal score;

    @Column(name = "is_deleted", columnDefinition = "TINYINT default 0")
    private Integer isDeleted = 0;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    // 构造方法
    public QuestionBank() {
        this.createTime = LocalDateTime.now();
    }

    public QuestionBank(Integer questionType, String content, String options, String answer, BigDecimal score) {
        this();
        this.questionType = questionType;
        this.content = content;
        this.options = options;
        this.answer = answer;
        this.score = score;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getQuestionType() { return questionType; }
    public void setQuestionType(Integer questionType) { this.questionType = questionType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "QuestionBank{" +
                "id=" + id +
                ", questionType=" + questionType +
                ", content='" + content + '\'' +
                ", options='" + options + '\'' +
                ", answer='" + answer + '\'' +
                ", score=" + score +
                ", isDeleted=" + isDeleted +
                ", createTime=" + createTime +
                '}';
    }
}