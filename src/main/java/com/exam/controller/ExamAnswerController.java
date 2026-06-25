package com.exam.controller;

import com.exam.dto.AnswerDTO;
import com.exam.dto.ResultDTO;
import com.exam.entity.ExamPaper;
import com.exam.repository.ExamPaperRepository;
import com.exam.service.ExamAnswerService;
import com.exam.service.ExamTimerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/exam")
public class ExamAnswerController {

    private static final Logger logger = LoggerFactory.getLogger(ExamAnswerController.class);

    @Autowired
    private ExamAnswerService examAnswerService;

    @Autowired
    private ExamTimerService examTimerService;

    @Autowired
    private ExamPaperRepository examPaperRepository;

    /**
     * 保存单题答案
     */
    @PostMapping("/answer/save")
    public ResponseEntity<ResultDTO> saveAnswer(@Valid @RequestBody AnswerDTO answerDTO,
                                                HttpSession session) {
        try {
            // 验证会话
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }
            logger.info("接收到答案保存请求: questionId={}, 原始答案={}, questionType={}, paperCode={}",
                    answerDTO.getQuestionId(), answerDTO.getAnswer(), answerDTO.getQuestionType(), answerDTO.getPaperCode());
            // 统一权限验证逻辑
            boolean hasAccess = validateQuestionAccess(answerDTO, examineeId);
            if (!hasAccess) {
                return ResponseEntity.ok(ResultDTO.error("无权操作该题目或试卷不存在"));
            }


            // 保存答案
            boolean success = examAnswerService.saveAnswer(answerDTO);

            if (success) {
                // 更新用时（如果有）- 从answerDTO中获取paperId用于时间更新
                Long paperId = getPaperIdFromAnswerDTO(answerDTO);
                if (answerDTO.getTimeUsed() != null && paperId != null) {
                    examTimerService.updateTimeUsed(paperId, answerDTO.getTimeUsed());
                }
                return ResponseEntity.ok(ResultDTO.success("答案保存成功"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("答案保存失败"));
            }

        } catch (Exception e) {
            logger.error("保存答案接口异常", e);
            return ResponseEntity.ok(ResultDTO.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 批量保存答案
     */
    @PostMapping("/answer/save-batch")
    public ResponseEntity<ResultDTO> saveAnswersBatch(@Valid @RequestBody java.util.List<AnswerDTO> answerDTOs,
                                                      HttpSession session) {
        try {
            // 验证会话
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }
//            todo日志打印删掉
            logger.info("接收到批量答案保存请求: 题目数量={}", answerDTOs.size());
            for (AnswerDTO dto : answerDTOs) {
                logger.debug("批量保存题目详情: questionId={}, 原始答案={}, questionType={}",
                        dto.getQuestionId(), dto.getAnswer(), dto.getQuestionType());
            }
            // 批量保存
            boolean success = examAnswerService.saveAnswersBatch(answerDTOs);

            if (success) {
                return ResponseEntity.ok(ResultDTO.success("答案批量保存成功"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("答案批量保存失败"));
            }

        } catch (Exception e) {
            logger.error("批量保存答案接口异常", e);
            return ResponseEntity.ok(ResultDTO.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 获取考试状态信息
     */
    @GetMapping("/status/{paperId}")
    public ResponseEntity<ResultDTO> getExamStatus(@PathVariable Long paperId, HttpSession session) {
        try {
            // 验证会话
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            // 获取状态信息
            long answeredCount = examAnswerService.getAnsweredCount(paperId);
            int remainingTime = examTimerService.getRemainingTime(paperId);
            boolean isTimeUp = examTimerService.isTimeUp(paperId);

            Map<String, Object> data = new HashMap<>();
            data.put("answeredCount", answeredCount);
            data.put("remainingTime", remainingTime);
            data.put("isTimeUp", isTimeUp);

            return ResponseEntity.ok(ResultDTO.success("获取状态成功", data));

        } catch (Exception e) {
            logger.error("获取考试状态异常: paperId={}", paperId, e);
            return ResponseEntity.ok(ResultDTO.error("获取状态失败"));
        }
    }

    /**
     * 更新考试时间
     */
    @PostMapping("/time/update")
    public ResponseEntity<ResultDTO> updateTime(@RequestParam Long paperId,
                                                @RequestParam Integer timeUsed,
                                                HttpSession session) {
        try {
            // 验证会话
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            boolean success = examTimerService.updateTimeUsed(paperId, timeUsed);

            if (success) {
                return ResponseEntity.ok(ResultDTO.success("时间更新成功"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("时间更新失败"));
            }

        } catch (Exception e) {
            logger.error("更新时间异常: paperId={}", paperId, e);
            return ResponseEntity.ok(ResultDTO.error("系统异常"));
        }
    }

    /**
     * 统一的权限验证方法
     */
    private boolean validateQuestionAccess(AnswerDTO answerDTO, Long examineeId) {
        try {
            Long paperId = answerDTO.getPaperId();
            String paperCode = answerDTO.getPaperCode();

            // 检查参数完整性
            if (paperId == null && paperCode == null) {
                logger.warn("权限验证失败: 试卷ID和试卷代码不能同时为空");
                return false;
            }

            // 如果提供了paperCode但没有paperId，尝试通过paperCode查找paperId
            if (paperId == null) {
                Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCode(paperCode);
                if (paperOpt.isPresent()) {
                    paperId = paperOpt.get().getId();
                    // 将找到的paperId设置回answerDTO，供后续使用
                    answerDTO.setPaperId(paperId);
                } else {
                    logger.warn("权限验证失败: 未找到对应的试卷, paperCode={}", paperCode);
                    return false;
                }
            }

            // 使用paperId进行权限验证
            return examAnswerService.validateQuestionAccess(
                    answerDTO.getQuestionId(),
                    paperId,
                    examineeId
            );

        } catch (Exception e) {
            logger.error("权限验证异常: answerDTO={}, examineeId={}", answerDTO, examineeId, e);
            return false;
        }
    }

    /**
     * 从AnswerDTO中获取paperId
     */
    private Long getPaperIdFromAnswerDTO(AnswerDTO answerDTO) {
        // 优先使用直接提供的paperId
        if (answerDTO.getPaperId() != null) {
            return answerDTO.getPaperId();
        }

        // 如果没有直接提供paperId，但提供了paperCode，则尝试查找
        if (answerDTO.getPaperCode() != null) {
            Optional<ExamPaper> paperOpt = examPaperRepository.findByPaperCode(answerDTO.getPaperCode());
            if (paperOpt.isPresent()) {
                return paperOpt.get().getId();
            }
        }

        return null;
    }
}