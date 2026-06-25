package com.exam.service;

import com.exam.dto.SubmitPaperDTO;
import com.exam.entity.ExamPaper;
import com.exam.entity.ExamSubmitRecord;
import com.exam.repository.ExamPaperRepository;
import com.exam.repository.ExamQuestionRepository;
import com.exam.repository.ExamSubmitRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class ExamSubmitService {

    private static final Logger logger = LoggerFactory.getLogger(ExamSubmitService.class);

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private ExamQuestionRepository examQuestionRepository;

    @Autowired
    private ExamSubmitRecordRepository examSubmitRecordRepository;

    @Autowired
    private AutoGradeService autoGradeService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * 提交试卷
     */
    @Transactional
    public boolean submitPaper(SubmitPaperDTO submitDTO, Long examineeId) {
        String submitToken = null;
        try {
            // 参数验证
            if (submitDTO.getPaperCode() == null || submitDTO.getPaperCode().trim().isEmpty()) {
                logger.error("提交试卷失败: 试卷代码为空, examineeId={}", examineeId);
                return false;
            }

            // 根据paperCode和examineeId获取试卷
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCodeAndExamineeId(
                    submitDTO.getPaperCode(), examineeId);

            if (!paperOpt.isPresent()) {
                logger.error("提交试卷失败: 试卷不存在, paperCode={}, examineeId={}",
                        submitDTO.getPaperCode(), examineeId);
                return false;
            }

            ExamPaper paper = paperOpt.get();
            // 使用数据库行锁检查状态，防止并发提交
            Optional<ExamPaper> lockedPaperOpt = examPaperRepository.findWithLockingById(paper.getId());
            if (!lockedPaperOpt.isPresent()) {
                logger.error("提交试卷失败: 获取试卷锁失败, paperId={}, paperCode={}",
                        paper.getId(), submitDTO.getPaperCode());
                return false;
            }

            ExamPaper lockedPaper = lockedPaperOpt.get();


            // 检查是否已提交
            if (lockedPaper.getStatus() != 0) {
                logger.warn("试卷已提交: paperId={}, paperCode={}, status={}",
                        lockedPaper.getId(), submitDTO.getPaperCode(), lockedPaper.getStatus());
                return true;
            }

            // 检查提交记录是否存在
            boolean alreadySubmitted = examSubmitRecordRepository.existsByPaperIdAndSubmitStatus(lockedPaper.getId(), 1);
            if (alreadySubmitted) {
                logger.warn("试卷已存在提交记录: paperId={}, paperCode={}",
                        lockedPaper.getId(), submitDTO.getPaperCode());
                return true;
            }

            // 生成提交令牌
            submitToken = generateSubmitToken();

            // 创建提交记录
            ExamSubmitRecord submitRecord = new ExamSubmitRecord(lockedPaper.getId(), submitToken);
            examSubmitRecordRepository.save(submitRecord);

            // 更新试卷状态
            lockedPaper.setStatus(1); // 已提交
            lockedPaper.setSubmitTime(LocalDateTime.now());

            // 计算实际用时
            if (submitDTO.getTimeUsed() != null && submitDTO.getTimeUsed() > 0) {
                lockedPaper.setTimeUsed(submitDTO.getTimeUsed());
            } else if (lockedPaper.getStartTime() != null) {
                long timeUsed = java.time.Duration.between(lockedPaper.getStartTime(), LocalDateTime.now()).getSeconds();
                lockedPaper.setTimeUsed((int) timeUsed);
            }

            examPaperRepository.save(lockedPaper);

            // 更新提交记录状态
            submitRecord.setSubmitStatus(1);
            try {
                examSubmitRecordRepository.save(submitRecord);
            } catch (DataIntegrityViolationException e) {
                logger.warn("试卷已存在提交记录: paperId={}", lockedPaper.getId());
                return true;
            }


            logger.info("试卷提交成功: paperId={}, paperCode={}, examineeId={}",
                    lockedPaper.getId(), submitDTO.getPaperCode(), examineeId);

            // 异步进行自动评分
            scheduleAutoGrading(lockedPaper.getId());

            return true;

        } catch (Exception e) {
            // 明确设置事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("提交试卷异常: paperCode={}, examineeId={}", submitDTO.getPaperCode(), examineeId, e);
            if (submitToken != null) {
                cleanupSubmitRecordByToken(submitToken);
            }
            return false;

        }
    }

    /**
     * 检查是否允许提交
     */
    public boolean canSubmitPaper(String paperCode, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCodeAndExamineeId(paperCode, examineeId);
            if (!paperOpt.isPresent()) {
                return false;
            }

            ExamPaper paper = paperOpt.get();

            if (paper.getStatus() != 0) {
                return false;
            }

            boolean alreadySubmitted = examSubmitRecordRepository.existsByPaperIdAndSubmitStatus(paper.getId(), 1);
            if (alreadySubmitted) {
                return false;
            }

            return !isExamTimeEnd(paper.getId(), examineeId);

        } catch (Exception e) {
            logger.error("检查提交权限异常: paperCode={}, examineeId={}", paperCode, examineeId, e);
            return false;
        }
    }

    /**
     * 开始考试
     */
    @Transactional
    public boolean startExam(String paperCode, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCodeAndExamineeId(paperCode, examineeId);
            if (!paperOpt.isPresent()) {
                logger.error("开始考试失败: 试卷不存在, paperCode={}, examineeId={}", paperCode, examineeId);
                return false;
            }

            ExamPaper paper = paperOpt.get();

            if (paper.getStatus() == 0 && paper.getStartTime() == null) {
                paper.setStartTime(LocalDateTime.now());
                examPaperRepository.save(paper);
                logger.info("考生开始考试: examineeId={}, paperCode={}", examineeId, paperCode);
            }

            return true;
        } catch (Exception e) {
            logger.error("开始考试失败: paperCode={}, examineeId={}", paperCode, examineeId, e);
            return false;
        }
    }

    /**
     * 检查考试时间是否结束
     */
    public boolean isExamTimeEnd(Long paperId, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                return true;
            }

            ExamPaper paper = paperOpt.get();
            if (!paper.getExamineeId().equals(examineeId)) {
                return true;
            }

            if (paper.getStartTime() != null && paper.getTimeLimit() != null) {
                LocalDateTime endTime = paper.getStartTime().plusSeconds(paper.getTimeLimit());
                return LocalDateTime.now().isAfter(endTime);
            }

            return false;
        } catch (Exception e) {
            logger.error("检查考试时间异常: paperId={}, examineeId={}", paperId, examineeId, e);
            return true;
        }
    }

    /**
     * 获取考试剩余时间
     */
    public Long getRemainingTime(String paperCode, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCodeAndExamineeId(paperCode, examineeId);
            if (!paperOpt.isPresent()) {
                return 0L;
            }

            ExamPaper paper = paperOpt.get();
            if (!paper.getExamineeId().equals(examineeId)) {
                return 0L;
            }

            if (paper.getStatus() != 0) {
                return 0L;
            }

            if (paper.getStartTime() != null && paper.getTimeLimit() != null) {
                LocalDateTime endTime = paper.getStartTime().plusSeconds(paper.getTimeLimit());
                java.time.Duration remaining = java.time.Duration.between(LocalDateTime.now(), endTime);
                return remaining.getSeconds() > 0 ? remaining.getSeconds() : 0;
            }

            return 0L;
        } catch (Exception e) {
            logger.error("获取剩余时间异常: paperCode={}, examineeId={}", paperCode, examineeId, e);
            return 0L;
        }
    }

    /**
     * 批量处理超时试卷 - 核心自动交卷方法
     */
    @Transactional
    public void processTimeoutPapers() {
        try {
            List<ExamPaper> timeoutPapers = examPaperRepository.findTimeoutPapers();

            logger.info("发现{}份超时试卷需要处理", timeoutPapers.size());

            for (ExamPaper paper : timeoutPapers) {
                try {
                    handleSingleTimeoutPaper(paper);

                    // 添加小延迟，避免数据库压力过大
                    try {
                        TimeUnit.MILLISECONDS.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                } catch (Exception e) {
                    logger.error("处理超时试卷失败: paperId={}, paperCode={}",
                            paper.getId(), paper.getPaperCode(), e);
                }
            }
        } catch (Exception e) {
            logger.error("批量处理超时试卷异常", e);
        }
    }

    /**
     * 处理单个超时试卷 - 简化版
     */
    private void handleSingleTimeoutPaper(ExamPaper paper) {
        String submitToken = null;
        try {
            // 使用数据库行锁获取试卷
            Optional<ExamPaper> lockedPaperOpt = examPaperRepository.findWithLockingById(paper.getId());
            if (!lockedPaperOpt.isPresent()) {
                logger.warn("自动交卷失败: 试卷不存在, paperId={}", paper.getId());
                return;
            }

            ExamPaper lockedPaper = lockedPaperOpt.get();

            // 检查状态，防止重复处理
            if (lockedPaper.getStatus() != 0) {
                logger.info("自动交卷跳过: 试卷状态已变更, paperId={}, status={}",
                        lockedPaper.getId(), lockedPaper.getStatus());
                return;
            }

            // 检查是否已存在提交记录
            boolean alreadySubmitted = examSubmitRecordRepository.existsByPaperIdAndSubmitStatus(lockedPaper.getId(), 1);
            if (alreadySubmitted) {
                logger.info("自动交卷跳过: 已存在提交记录, paperId={}", lockedPaper.getId());
                return;
            }

            // 生成提交令牌
            submitToken = generateSubmitToken();

            // 创建提交记录
            ExamSubmitRecord submitRecord = new ExamSubmitRecord(lockedPaper.getId(), submitToken);
            examSubmitRecordRepository.save(submitRecord);

            // 更新试卷状态
            lockedPaper.setStatus(1);
            lockedPaper.setSubmitTime(LocalDateTime.now());

            // 设置用时为考试时长
            if (lockedPaper.getTimeLimit() != null) {
                lockedPaper.setTimeUsed(lockedPaper.getTimeLimit());
            }

            examPaperRepository.save(lockedPaper);

            // 更新提交记录状态
            submitRecord.setSubmitStatus(1);
            examSubmitRecordRepository.save(submitRecord);

            logger.info("超时自动交卷完成: paperId={}, paperCode={}, examineeId={}",
                    lockedPaper.getId(), lockedPaper.getPaperCode(), lockedPaper.getExamineeId());

            // 异步进行自动评分（基于已保存的答案）
            scheduleAutoGradingForTimeoutPaper(lockedPaper.getId());

        } catch (Exception e) {
            // 明确设置事务回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            logger.error("处理超时自动交卷异常: paperId={}, paperCode={}",
                    paper.getId(), paper.getPaperCode(), e);

            if (submitToken != null) {
                cleanupSubmitRecordByToken(submitToken);
            }
        }
    }

    /**
     * 根据paperCode获取试卷ID
     */
    public Long getPaperIdByCode(String paperCode, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCodeAndExamineeId(paperCode, examineeId);
            return paperOpt.map(ExamPaper::getId).orElse(null);
        } catch (Exception e) {
            logger.error("根据paperCode获取试卷ID异常: paperCode={}, examineeId={}", paperCode, examineeId, e);
            return null;
        }
    }

    /**
     * 异步调度自动评分
     */
    @Async
    protected void scheduleAutoGrading(Long paperId) {
        executeAutoGrading(paperId, "正常提交");
    }

    /**
     * 异步调度超时试卷自动评分
     */
    @Async
    protected void scheduleAutoGradingForTimeoutPaper(Long paperId) {
        executeAutoGrading(paperId, "超时自动提交");
    }

    /**
     * 执行自动评分
     */
    private void executeAutoGrading(Long paperId, String submitType) {
        try {
            // 等待事务提交
            TimeUnit.SECONDS.sleep(2);

            transactionTemplate.execute(status -> {
                try {
                    autoGradeService.autoGradePaper(paperId);
                    logger.info("{}自动评分完成: paperId={}", submitType, paperId);
                } catch (Exception e) {
                    logger.error("{}自动评分异常: paperId={}", submitType, paperId, e);
                }
                return null;
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("{}自动评分调度被中断: paperId={}", submitType, paperId, e);
        } catch (Exception e) {
            logger.error("{}自动评分调度异常: paperId={}", submitType, paperId, e);
        }
    }

    /**
     * 生成提交令牌
     */
    private String generateSubmitToken() {
        return UUID.randomUUID().toString().replace("-", "") + System.currentTimeMillis();
    }

    /**
     * 根据令牌清理提交记录
     */
    private void cleanupSubmitRecordByToken(String submitToken) {
        try {
            examSubmitRecordRepository.deleteBySubmitToken(submitToken);
            logger.info("清理提交记录: submitToken={}", submitToken);
        } catch (Exception e) {
            logger.error("清理提交记录异常: submitToken={}", submitToken, e);
        }
    }

    /**
     * 清理提交记录
     */
    @Transactional
    public void cleanupSubmitRecord(Long paperId) {
        try {
            examSubmitRecordRepository.deleteByPaperId(paperId);
            logger.info("清理提交记录: paperId={}", paperId);
        } catch (Exception e) {
            logger.error("清理提交记录异常: paperId={}", paperId, e);
        }
    }
}