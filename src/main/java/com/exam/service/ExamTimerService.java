package com.exam.service;

import com.exam.entity.ExamPaper;
import com.exam.repository.ExamPaperRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ExamTimerService {

    private static final Logger logger = LoggerFactory.getLogger(ExamTimerService.class);

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private AutoGradeService autoGradeService;

    /**
     * 更新考试用时
     */
    @Transactional
    public boolean updateTimeUsed(Long paperId, Integer timeUsed) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (paperOpt.isPresent()) {
                ExamPaper paper = paperOpt.get();
                paper.setTimeUsed(timeUsed);
                examPaperRepository.save(paper);

                logger.debug("更新考试用时: paperId={}, timeUsed={}", paperId, timeUsed);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("更新考试用时异常: paperId={}", paperId, e);
            return false;
        }
    }

    /**
     * 检查考试是否超时
     */
    public boolean isTimeUp(Long paperId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (paperOpt.isPresent()) {
                ExamPaper paper = paperOpt.get();
                return paper.getTimeUsed() >= paper.getTimeLimit();
            }
            return false;
        } catch (Exception e) {
            logger.error("检查考试超时异常: paperId={}", paperId, e);
            return true; // 异常时认为超时，防止无限考试
        }
    }

    /**
     * 异步处理超时自动交卷
     */
    @Async
    @Transactional
    public void handleAutoSubmit(Long paperId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (paperOpt.isPresent()) {
                ExamPaper paper = paperOpt.get();

                if (paper.getStatus() == 0 && isTimeUp(paperId)) { // 进行中且超时
                    logger.info("考试超时自动交卷: paperId={}", paperId);

                    // 更新试卷状态
                    paper.setStatus(1); // 已提交
                    paper.setSubmitTime(LocalDateTime.now());
                    examPaperRepository.save(paper);

                    // 自动评分
                    autoGradeService.autoGradePaper(paperId);

                    logger.info("超时自动交卷完成: paperId={}", paperId);
                }
            }
        } catch (Exception e) {
            logger.error("处理自动交卷异常: paperId={}", paperId, e);
        }
    }

    /**
     * 获取剩余时间
     */
    public Integer getRemainingTime(Long paperId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (paperOpt.isPresent()) {
                ExamPaper paper = paperOpt.get();
                int remaining = paper.getTimeLimit() - paper.getTimeUsed();
                return Math.max(0, remaining);
            }
            return 0;
        } catch (Exception e) {
            logger.error("获取剩余时间异常: paperId={}", paperId, e);
            return 0;
        }
    }
}