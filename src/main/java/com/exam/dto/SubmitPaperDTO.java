package com.exam.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

public class SubmitPaperDTO {

    private Long paperId;

    @NotNull(message = "试卷编号不能为空")
    private String paperCode;

    private Integer timeUsed;

    public List<AnswerDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerDTO> answers) {
        this.answers = answers;
    }

    private List<AnswerDTO> answers; // 新增答案列表

    // 构造方法
    public SubmitPaperDTO() {
    }

    // Getter 和 Setter 方法
    public Long getPaperId() {
        return paperId;
    }

    public void setPaperId(Long paperId) {
        this.paperId = paperId;
    }

    public String getPaperCode() {
        return paperCode;
    }

    public void setPaperCode(String paperCode) {
        this.paperCode = paperCode;
    }

    public Integer getTimeUsed() {
        return timeUsed;
    }

    public void setTimeUsed(Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    @Override
    public String toString() {
        return "SubmitPaperDTO{" +
                "paperId=" + paperId +
                ", paperCode='" + paperCode + '\'' +
                ", timeUsed=" + timeUsed +
                '}';
    }
}