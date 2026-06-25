package com.exam.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_submit_record")
public class ExamSubmitRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paper_id", nullable = false, unique = true)
    private Long paperId;

    @Column(name = "submit_token", nullable = false, length = 64)
    private String submitToken;

    @Column(name = "submit_status")
    private Integer submitStatus = 0; // 0-提交中, 1-提交完成

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 构造方法
    public ExamSubmitRecord() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    public ExamSubmitRecord(Long paperId, String submitToken) {
        this();
        this.paperId = paperId;
        this.submitToken = submitToken;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPaperId() { return paperId; }
    public void setPaperId(Long paperId) { this.paperId = paperId; }

    public String getSubmitToken() { return submitToken; }
    public void setSubmitToken(String submitToken) { this.submitToken = submitToken; }

    public Integer getSubmitStatus() { return submitStatus; }
    public void setSubmitStatus(Integer submitStatus) { this.submitStatus = submitStatus; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    @Override
    public String toString() {
        return "ExamSubmitRecord{" +
                "id=" + id +
                ", paperId=" + paperId +
                ", submitToken='" + submitToken + '\'' +
                ", submitStatus=" + submitStatus +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}