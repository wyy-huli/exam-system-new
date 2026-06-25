package com.exam.service;

import com.exam.dto.PaperDTO;
import com.exam.dto.QuestionDTO;
import com.exam.entity.ExamPaper;
import com.exam.entity.ExamQuestion;
import com.exam.entity.Examinee;
import com.exam.entity.QuestionBank;
import com.exam.repository.ExamPaperRepository;
import com.exam.repository.ExamQuestionRepository;
import com.exam.repository.QuestionBankRepository;
import com.exam.util.PaperCodeGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaperGenerateService {

    private static final Logger logger = LoggerFactory.getLogger(PaperGenerateService.class);

    @Autowired
    private QuestionBankRepository questionBankRepository;

    @Autowired
    private ExamPaperRepository examPaperRepository;

    @Autowired
    private ExamQuestionRepository examQuestionRepository;

    @Autowired
    private PaperCodeGenerator paperCodeGenerator;

    @Autowired
    private ObjectMapper objectMapper;

    // 题目数量配置
    @Value("${exam.single-choice.count:30}")
    private int singleChoiceCount;

    @Value("${exam.multi-choice.count:30}")
    private int multiChoiceCount;

    @Value("${exam.fill-blank.count:10}")
    private int fillBlankCount;

    @Value("${exam.judgment.count:20}")
    private int judgmentCount;

    /**
     * 为考生生成试卷
     */
    @Transactional
    public String generatePaper(Examinee examinee) {
        try {
            // 1. 生成试卷编号
            String paperCode = paperCodeGenerator.generatePaperCode();

            // 2. 创建试卷记录
            ExamPaper examPaper = new ExamPaper(paperCode, examinee.getId(), examinee.getExamineeNumber());
            examPaper.setTimeLimit(3600); // 1小时

            ExamPaper savedPaper = examPaperRepository.save(examPaper);
            logger.info("创建试卷记录成功: paperCode={}, examineeId={}", paperCode, examinee.getId());

            // 3. 生成试卷题目
            List<ExamQuestion> examQuestions = generateExamQuestions(savedPaper.getId());
            examQuestionRepository.saveAllQuestions(examQuestions);

            logger.info("生成试卷题目成功: paperId={}, 题目数量={}", savedPaper.getId(), examQuestions.size());

            return paperCode;

        } catch (Exception e) {
            logger.error("生成试卷失败: examineeId={}, error={}", examinee.getId(), e.getMessage(), e);
            throw new RuntimeException("试卷生成失败", e);
        }
    }

    /**
     * 生成试卷题目
     */
    private List<ExamQuestion> generateExamQuestions(Long paperId) {
        List<ExamQuestion> examQuestions = new ArrayList<>();
        int order = 1;

        // 1. 生成单选题
        List<QuestionBank> singleChoiceQuestions = questionBankRepository.findRandomByQuestionType(1, singleChoiceCount);
        examQuestions.addAll(convertToExamQuestions(paperId, singleChoiceQuestions, order));
        order += singleChoiceQuestions.size();

        // 2. 生成多选题
        List<QuestionBank> multiChoiceQuestions = questionBankRepository.findRandomByQuestionType(2, multiChoiceCount);
        examQuestions.addAll(convertToExamQuestions(paperId, multiChoiceQuestions, order));
        order += multiChoiceQuestions.size();

        // 3. 生成填空题
        List<QuestionBank> fillBlankQuestions = questionBankRepository.findRandomByQuestionType(3, fillBlankCount);
        examQuestions.addAll(convertToExamQuestions(paperId, fillBlankQuestions, order));
        order += fillBlankQuestions.size();

        // 4. 生成判断题
        List<QuestionBank> judgmentQuestions = questionBankRepository.findRandomByQuestionType(4, judgmentCount);
        examQuestions.addAll(convertToExamQuestions(paperId, judgmentQuestions, order));

        return examQuestions;
    }

    /**
     * 将题库题目转换为试卷题目
     */
    private List<ExamQuestion> convertToExamQuestions(Long paperId, List<QuestionBank> questions, int startOrder) {
        List<ExamQuestion> examQuestions = new ArrayList<>();
        int order = startOrder;

        for (QuestionBank question : questions) {
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setPaperId(paperId);
            examQuestion.setQuestionId(question.getId());
            examQuestion.setQuestionType(question.getQuestionType());
            examQuestion.setContent(question.getContent());
            examQuestion.setOptions(question.getOptions());
            examQuestion.setCorrectAnswer(question.getAnswer());
            examQuestion.setScore(question.getScore());
            examQuestion.setQuestionOrder(order++);

            examQuestions.add(examQuestion);
        }

        return examQuestions;
    }

    /**
     * 根据试卷编号获取试卷详情
     */
    public PaperDTO getPaperByCode(String paperCode) {
        try {
            ExamPaper examPaper = examPaperRepository.findByPaperCode(paperCode)
                    .orElseThrow(() -> new RuntimeException("试卷不存在"));

            List<ExamQuestion> examQuestions = examQuestionRepository.findByPaperId(examPaper.getId());

            PaperDTO paperDTO = new PaperDTO();
            paperDTO.setPaperCode(examPaper.getPaperCode());
            paperDTO.setExamineeId(examPaper.getExamineeId());
            paperDTO.setExamineeNumber(examPaper.getExamineeNumber());
            paperDTO.setTimeLimit(examPaper.getTimeLimit());
            paperDTO.setTimeUsed(examPaper.getTimeUsed());

            // 转换题目数据
            List<QuestionDTO> questionDTOs = examQuestions.stream()
                    .map(this::convertToQuestionDTO)
                    .collect(Collectors.toList());

            paperDTO.setQuestions(questionDTOs);

            return paperDTO;

        } catch (Exception e) {
            logger.error("获取试卷详情失败: paperCode={}, error={}", paperCode, e.getMessage(), e);
            throw new RuntimeException("获取试卷失败", e);
        }
    }

    /**
     * 转换题目实体为DTO
     */
    private QuestionDTO convertToQuestionDTO(ExamQuestion examQuestion) {
        try {
            QuestionDTO questionDTO = new QuestionDTO();
            questionDTO.setId(examQuestion.getId());
            questionDTO.setQuestionId(examQuestion.getQuestionId());
            questionDTO.setQuestionType(examQuestion.getQuestionType());
            questionDTO.setContent(examQuestion.getContent());
            questionDTO.setCandidateAnswer(examQuestion.getCandidateAnswer());
            questionDTO.setScore(examQuestion.getScore());
            questionDTO.setQuestionOrder(examQuestion.getQuestionOrder());
            questionDTO.setIsAnswered(examQuestion.getIsAnswered());

            // 解析选项JSON
            if (examQuestion.getOptions() != null && !examQuestion.getOptions().isEmpty()) {
                List<String> options = objectMapper.readValue(examQuestion.getOptions(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                questionDTO.setOptions(options);
            }

            return questionDTO;
        } catch (JsonProcessingException e) {
            logger.error("解析题目选项失败: questionId={}", examQuestion.getId(), e);
            return new QuestionDTO();
        }
    }

    /**
     * 检查题库题目数量是否足够
     */
    public boolean checkQuestionBankSufficient() {
        try {
            long singleCount = questionBankRepository.countByQuestionType(1);
            long multiCount = questionBankRepository.countByQuestionType(2);
            long fillCount = questionBankRepository.countByQuestionType(3);
            long judgeCount = questionBankRepository.countByQuestionType(4);

            boolean sufficient = singleCount >= singleChoiceCount &&
                    multiCount >= multiChoiceCount &&
                    fillCount >= fillBlankCount &&
                    judgeCount >= judgmentCount;

            if (!sufficient) {
                logger.warn("题库题目不足: 单选{}/{}, 多选{}/{}, 填空{}/{}, 判断{}/{}",
                        singleCount, singleChoiceCount, multiCount, multiChoiceCount,
                        fillCount, fillBlankCount, judgeCount, judgmentCount);
            }

            return sufficient;

        } catch (Exception e) {
            logger.error("检查题库题目数量失败", e);
            return false;
        }
    }
}