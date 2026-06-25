package com.exam.service;

import com.exam.dto.ExamResultDTO;
import com.exam.dto.QuestionResultDTO;
import com.exam.entity.ExamPaper;
import com.exam.entity.ExamQuestion;
import com.exam.repository.ExamPaperRepository;
import com.exam.repository.ExamQuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AutoGradeService {

    private static final Logger logger = LoggerFactory.getLogger(AutoGradeService.class);

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private ExamQuestionRepository examQuestionRepository;

    /**
     * 自动评卷
     */

    @Transactional
    public boolean autoGradePaper(Long paperId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                logger.error("评卷失败: 试卷不存在, paperId={}", paperId);
                return false;
            }

            ExamPaper paper = paperOpt.get();

            // 允许已批改试卷重新评分
            if (paper.getStatus() != 1 && paper.getStatus() != 2) { // 不是已提交或已批改状态
                logger.warn("评卷失败: 试卷状态不正确, paperId={}, status={}", paperId, paper.getStatus());
                return false;
            }

            // 获取试卷所有题目
            List<ExamQuestion> questions = examQuestionRepository.findByPaperId(paperId);

            // 计算总分和得分
            BigDecimal totalScore = BigDecimal.ZERO;
            BigDecimal obtainedScore = BigDecimal.ZERO;

            for (ExamQuestion question : questions) {
                totalScore = totalScore.add(question.getScore());

                // 评分
                BigDecimal questionScore = gradeQuestion(question);
                question.setObtainedScore(questionScore);
                obtainedScore = obtainedScore.add(questionScore);
            }

            // 更新试卷分数和状态
            paper.setTotalScore(totalScore);
            paper.setObtainedScore(obtainedScore);
            paper.setStatus(2); // 已批改
            examPaperRepository.save(paper);

            // 批量更新题目得分
            examQuestionRepository.saveAll(questions);

            logger.info("自动评卷完成: paperId={}, 总分={}, 得分={}, 状态={}",
                    paperId, totalScore, obtainedScore, paper.getStatus());

            return true;

        } catch (Exception e) {
            logger.error("自动评卷异常: paperId={}", paperId, e);
            return false;
        }
    }

    /**
     * 单题评分
     */
    private BigDecimal gradeQuestion(ExamQuestion question) {
        if (question.getCandidateAnswer() == null || question.getCandidateAnswer().trim().isEmpty()) {
            return BigDecimal.ZERO; // 未答题得0分
        }

        String candidateAnswer = question.getCandidateAnswer().trim();
        String correctAnswer = question.getCorrectAnswer().trim();

        try {
            switch (question.getQuestionType()) {
                case 1: // 单选题
                    return gradeSingleChoice(candidateAnswer, correctAnswer, question.getScore());

                case 2: // 多选题
                    return gradeMultiChoice(candidateAnswer, correctAnswer, question.getScore());

                case 3: // 填空题
                    return gradeFillBlank(candidateAnswer, correctAnswer, question.getScore());

                case 4: // 判断题
                    return gradeJudgment(candidateAnswer, correctAnswer, question.getScore());

                default:
                    logger.warn("未知题目类型: questionId={}, type={}", question.getId(), question.getQuestionType());
                    return BigDecimal.ZERO;
            }
        } catch (Exception e) {
            logger.error("评分异常: questionId={}", question.getId(), e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 单选题评分
     */
    private BigDecimal gradeSingleChoice(String candidateAnswer, String correctAnswer, BigDecimal score) {
        return candidateAnswer.equals(correctAnswer) ? score : BigDecimal.ZERO;
    }

    /**
     * 多选题评分（全对才得分）
     */
    private BigDecimal gradeMultiChoice(String candidateAnswer, String correctAnswer, BigDecimal score) {
        // 对答案进行排序后比较（考虑到选项顺序可能不同）
        String sortedCandidate = sortMultiChoiceAnswer(candidateAnswer);
        String sortedCorrect = sortMultiChoiceAnswer(correctAnswer);

        return sortedCandidate.equals(sortedCorrect) ? score : BigDecimal.ZERO;
    }

    /**
     * 对多选题答案进行排序
     */
    private String sortMultiChoiceAnswer(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            return "";
        }

        // 分割答案并排序
        String[] parts = answer.split(",");
        java.util.Arrays.sort(parts);
        return String.join(",", parts);
    }

    /**
     * 填空题评分（严格匹配）
     */
    private BigDecimal gradeFillBlank(String candidateAnswer, String correctAnswer, BigDecimal score) {
        return candidateAnswer.equalsIgnoreCase(correctAnswer) ? score : BigDecimal.ZERO;
    }

    /**
     * 判断题评分
     */
    private BigDecimal gradeJudgment(String candidateAnswer, String correctAnswer, BigDecimal score) {
        return candidateAnswer.equals(correctAnswer) ? score : BigDecimal.ZERO;
    }

    /**
     * 获取考试结果
     */
    public ExamResultDTO getExamResult(Long paperId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                throw new RuntimeException("试卷不存在");
            }

            ExamPaper paper = paperOpt.get();
            if (paper.getStatus() != 2) { // 不是已批改状态
                throw new RuntimeException("试卷尚未批改完成");
            }

            // 获取题目结果
            List<ExamQuestion> questions = examQuestionRepository.findByPaperId(paperId);
            List<QuestionResultDTO> questionResults = questions.stream()
                    .map(this::convertToQuestionResultDTO)
                    .collect(Collectors.toList());

            // 构建结果DTO
            ExamResultDTO result = new ExamResultDTO();
            result.setPaperCode(paper.getPaperCode());
            result.setExamineeNumber(paper.getExamineeNumber());
            result.setTotalScore(paper.getTotalScore());
            result.setObtainedScore(paper.getObtainedScore());
            result.setTimeUsed(paper.getTimeUsed());
            result.setTimeLimit(paper.getTimeLimit());
            result.setQuestionResults(questionResults);

            if (paper.getSubmitTime() != null) {
                result.setSubmitTime(paper.getSubmitTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }

            return result;

        } catch (Exception e) {
            logger.error("获取考试结果异常: paperId={}", paperId, e);
            throw new RuntimeException("获取考试结果失败", e);
        }
    }

    /**
     * 转换题目结果为DTO
     */
    private QuestionResultDTO convertToQuestionResultDTO(ExamQuestion question) {
        QuestionResultDTO result = new QuestionResultDTO();
        result.setQuestionId(question.getQuestionId());
        result.setQuestionType(question.getQuestionType());
        result.setContent(question.getContent());
        result.setCorrectAnswer(question.getCorrectAnswer());
        result.setCandidateAnswer(question.getCandidateAnswer());
        result.setScore(question.getScore());
        result.setObtainedScore(question.getObtainedScore());
        result.setIsCorrect(question.getObtainedScore().compareTo(question.getScore()) == 0);

        return result;
    }
}