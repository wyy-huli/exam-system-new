package com.exam.service;

import com.exam.dto.AnswerDTO;
import com.exam.entity.ExamPaper;
import com.exam.entity.ExamQuestion;
import com.exam.repository.ExamPaperRepository;
import com.exam.repository.ExamQuestionRepository;
import com.exam.util.AnswerConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ExamAnswerService {

    private static final Logger logger = LoggerFactory.getLogger(ExamAnswerService.class);

    @Autowired
    private ExamQuestionRepository examQuestionRepository;

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private AnswerConverter answerConverter;

    /**
     * 保存考生答案
     */
    @Transactional
    public boolean saveAnswer(AnswerDTO answerDTO) {
        try {
            // 验证参数
            if (answerDTO.getQuestionId() == null) {
                logger.warn("保存答案失败: 题目ID不能为空");
                return false;
            }
            Long paperId = answerDTO.getPaperId();

            // 如果paperId为空，但提供了paperCode，则通过paperCode查找paperId
            if (paperId == null && answerDTO.getPaperCode() != null) {
                Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCode(answerDTO.getPaperCode());
                if (paperOpt.isPresent()) {
                    paperId = paperOpt.get().getId();
                    logger.debug("通过paperCode找到paperId: paperCode={}, paperId={}", answerDTO.getPaperCode(), paperId);
                } else {
                    logger.warn("保存答案失败: 未找到对应的试卷, paperCode={}", answerDTO.getPaperCode());
                    return false;
                }
            }
            if (paperId == null) {
                logger.warn("保存答案失败: 试卷ID和试卷代码不能同时为空");
                return false;
            }

            // 获取答题时间，如果没有则设为0
            Integer timeUsed = answerDTO.getTimeUsed() != null ? answerDTO.getTimeUsed() : 0;
            // 转换答案格式：数字索引 -> 字母
            String answerToSave = answerDTO.getAnswer();
            if (answerDTO.getQuestionType() != null && answerToSave != null && !answerToSave.trim().isEmpty()) {
                // 转换答案格式：数字索引 -> 字母
                String convertedAnswer = answerConverter.convertToLetterAnswer(
                        answerToSave,
                        answerDTO.getQuestionType()
                );
                answerToSave = convertedAnswer;
                logger.info("答案格式转换: 原始答案={}, 转换后答案={}, 题目类型={}",
                        answerDTO.getAnswer(), convertedAnswer, answerDTO.getQuestionType());
            }
            // 更新考生答案和答题时间
            int updated = examQuestionRepository.updateCandidateAnswerWithTime(
                    answerDTO.getQuestionId(),
                    paperId,
                    answerToSave,  // 使用转换后的答案
                    timeUsed
            );
            if (updated > 0) {
                logger.debug("保存答案成功: questionId={}, paperId={}, answer={}, timeUsed={}",
                        answerDTO.getQuestionId(), paperId, answerDTO.getAnswer(), timeUsed);
                return true;
            } else {
                logger.warn("保存答案失败: 未找到对应题目, questionId={}, paperId={}",
                        answerDTO.getQuestionId(), paperId);
                return false;
            }

        } catch (Exception e) {
            logger.error("保存答案异常: questionId={}, paperCode={}, error={}",
                    answerDTO.getQuestionId(), answerDTO.getPaperCode(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * 批量保存答案（用于自动保存）
     */
    @Transactional
    public boolean saveAnswersBatch(java.util.List<AnswerDTO> answerDTOs) {
        try {
            int successCount = 0;

            for (AnswerDTO answerDTO : answerDTOs) {
                String originalAnswer = answerDTO.getAnswer();
                if (answerDTO.getQuestionType() != null && originalAnswer != null && !originalAnswer.trim().isEmpty()) {
                    String convertedAnswer = answerConverter.convertToLetterAnswer(
                            originalAnswer,
                            answerDTO.getQuestionType()
                    );
                    // 创建新的DTO对象以避免修改原始对象
                    AnswerDTO convertedDTO = new AnswerDTO();
                    convertedDTO.setQuestionId(answerDTO.getQuestionId());
                    convertedDTO.setPaperId(answerDTO.getPaperId());
                    convertedDTO.setPaperCode(answerDTO.getPaperCode());
                    convertedDTO.setAnswer(convertedAnswer);  // 使用转换后的答案
                    convertedDTO.setTimeUsed(answerDTO.getTimeUsed());
                    convertedDTO.setQuestionType(answerDTO.getQuestionType());

                    if (saveAnswer(convertedDTO)) {
                        successCount++;
                    }
                } else {
                    // 如果没有需要转换的答案，直接保存
                    if (saveAnswer(answerDTO)) {
                        successCount++;
                    }
                }
            }

            logger.info("批量保存答案完成: 总数={}, 成功={}", answerDTOs.size(), successCount);
            return successCount > 0;

        } catch (Exception e) {
            logger.error("批量保存答案异常", e);
            return false;
        }
    }

    /**
     * 获取已答题数量
     */
    public long getAnsweredCount(Long paperId) {
        try {
            return examQuestionRepository.countAnsweredQuestions(paperId);
        } catch (Exception e) {
            logger.error("获取已答题数量异常: paperId={}", paperId, e);
            return 0;
        }
    }

    /**
     * 验证考生是否有权操作该题目
     */
    public boolean validateQuestionAccess(Long questionId, Long paperId, Long examineeId) {
        try {
            // 验证参数完整性
            if (questionId == null || paperId == null || examineeId == null) {
                logger.warn("权限验证失败: 参数不完整, questionId={}, paperId={}, examineeId={}",
                        questionId, paperId, examineeId);
                return false;
            }

            // 验证题目和试卷的关联关系
            Optional<ExamQuestion> questionOpt = examQuestionRepository.findById(questionId);
            if (!questionOpt.isPresent()) {
                logger.warn("权限验证失败: 题目不存在, questionId={}", questionId);
                return false;
            }

            ExamQuestion question = questionOpt.get();

            // 安全地获取 paperId，避免 NPE
            Long questionPaperId = question.getPaperId();
            if (questionPaperId == null) {
                logger.warn("权限验证失败: 题目未关联试卷, questionId={}", questionId);
                return false;
            }

            if (!paperId.equals(questionPaperId)) {
                logger.warn("权限验证失败: 题目与试卷不匹配, questionId={}, paperId={}, questionPaperId={}",
                        questionId, paperId, questionPaperId);
                return false;
            }

            // 验证试卷是否存在
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                logger.warn("权限验证失败: 试卷不存在, paperId={}", paperId);
                return false;
            }


            ExamPaper paper = paperOpt.get();

            // 安全地获取 examineeId，避免 NPE
            Long paperExamineeId = paper.getExamineeId();
            if (paperExamineeId == null) {
                logger.warn("权限验证失败: 试卷未关联考生, paperId={}", paperId);
                return false;
            }
            // 验证考生与试卷的关联
            if (!examineeId.equals(paperExamineeId)) {
                logger.warn("权限验证失败: 考生与试卷不匹配, examineeId={}, paperExamineeId={}",
                        examineeId, paperExamineeId);
                return false;
            }
            // 安全获取试卷状态
            Integer paperStatus = paper.getStatus();
            if (paperStatus == null) {
                logger.warn("权限验证失败: 试卷状态为空, paperId={}", paperId);
                return false;
            }
            // 验证试卷状态（假设0是进行中状态）
            if (paperStatus != 0) {
                logger.warn("权限验证失败: 试卷状态不允许答题, paperId={}, status={}", paperId, paperStatus);
                return false;
            }


            logger.debug("权限验证通过: questionId={}, paperId={}, examineeId={}",
                    questionId, paperId, examineeId);
            return true;

        } catch (Exception e) {
            logger.error("验证题目访问权限异常: questionId={}, paperId={}, examineeId={}",
                    questionId, paperId, examineeId, e);
            return false;
        }
    }
}