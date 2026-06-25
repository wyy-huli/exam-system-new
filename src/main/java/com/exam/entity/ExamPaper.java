package com.exam.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_paper")
public class ExamPaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paper_code", nullable = false, unique = true, length = 32)
    private String paperCode;

    @Column(name = "examinee_id", nullable = false)
    private Long examineeId;

    @Column(name = "examinee_number", nullable = false, length = 20)
    private String examineeNumber;

    @Column(name = "total_score", precision = 5, scale = 2)
    private BigDecimal totalScore = BigDecimal.ZERO;

    @Column(name = "obtained_score", precision = 5, scale = 2)
    private BigDecimal obtainedScore = BigDecimal.ZERO;

    @Column(name = "time_used")
    private Integer timeUsed = 0;

    @Column(name = "time_limit")
    private Integer timeLimit = 3600; // 默认1小时

    @Column(name = "status")
    private Integer status = 0; // 0-进行中, 1-已提交, 2-已批改

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "submit_time")
    private LocalDateTime submitTime;

    @Column(name = "is_deleted", columnDefinition = "TINYINT default 0")
    private Integer isDeleted = 0;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 构造方法
    public ExamPaper() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        this.startTime = LocalDateTime.now();
    }

    public ExamPaper(String paperCode, Long examineeId, String examineeNumber) {
        this();
        this.paperCode = paperCode;
        this.examineeId = examineeId;
        this.examineeNumber = examineeNumber;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPaperCode() { return paperCode; }
    public void setPaperCode(String paperCode) { this.paperCode = paperCode; }

    public Long getExamineeId() { return examineeId; }
    public void setExamineeId(Long examineeId) { this.examineeId = examineeId; }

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

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }

    public Integer getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Integer isDeleted) { this.isDeleted = isDeleted; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    @Override
    public String toString() {
        return "ExamPaper{" +
                "id=" + id +
                ", paperCode='" + paperCode + '\'' +
                ", examineeId=" + examineeId +
                ", examineeNumber='" + examineeNumber + '\'' +
                ", totalScore=" + totalScore +
                ", obtainedScore=" + obtainedScore +
                ", timeUsed=" + timeUsed +
                ", timeLimit=" + timeLimit +
                ", status=" + status +
                ", startTime=" + startTime +
                ", submitTime=" + submitTime +
                ", isDeleted=" + isDeleted +
                '}';
    }
}