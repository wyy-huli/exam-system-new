package com.exam.controller;

import com.exam.dto.ExamResultDTO;
import com.exam.dto.ResultDTO;
import com.exam.dto.SubmitPaperDTO;
import com.exam.entity.ExamPaper;
import com.exam.repository.ExamPaperRepository;
import com.exam.service.AutoGradeService;
import com.exam.service.ExamSubmitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/exam")
public class ExamSubmitController {

    private static final Logger logger = LoggerFactory.getLogger(ExamSubmitController.class);

    @Autowired
    private ExamSubmitService examSubmitService;

    @Autowired
    private AutoGradeService autoGradeService;

    @Autowired
    private ExamPaperRepository examPaperRepository;

    /**
     * 提交试卷API - POST
     */
    @PostMapping("/submit")
    @ResponseBody
    public ResponseEntity<ResultDTO> submitPaper(@Valid @RequestBody SubmitPaperDTO submitDTO,
                                                 HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            String paperCode = submitDTO.getPaperCode();
            if (paperCode == null || paperCode.trim().isEmpty()) {
                return ResponseEntity.ok(ResultDTO.error("试卷代码不能为空"));
            }

            logger.info("开始提交试卷: examineeId={}, paperCode={}", examineeId, paperCode);

            // 确保session中有paperCode（用于后续结果页面）
            session.setAttribute("paperCode", paperCode);
            logger.info("设置session paperCode: {}", paperCode);

            if (!examSubmitService.canSubmitPaper(paperCode, examineeId)) {
                return ResponseEntity.ok(ResultDTO.error("试卷已提交，不能重复提交"));
            }

            boolean success = examSubmitService.submitPaper(submitDTO, examineeId);

            if (success) {
                logger.info("考生提交试卷成功: examineeId={}, paperCode={}", examineeId, paperCode);

                // 立即进行自动评分
                Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
                if (paperId != null) {
                    logger.info("提交后开始自动评分: paperId={}", paperId);
                    boolean gradingSuccess = autoGradeService.autoGradePaper(paperId);
                    logger.info("自动评分结果: paperId={}, success={}", paperId, gradingSuccess);
                }
                // 返回重定向URL
                return ResponseEntity.ok(ResultDTO.success("试卷提交成功", "/exam/result"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("试卷提交失败"));
            }

        } catch (Exception e) {
            logger.error("提交试卷接口异常: paperCode={}", submitDTO.getPaperCode(), e);
            return ResponseEntity.ok(ResultDTO.error("系统异常，请稍后重试"));
        }
    }

    /**
     * 检查提交状态
     */
    @GetMapping("/check-submit-status")
    @ResponseBody
    public ResponseEntity<ResultDTO> checkSubmitStatus(@RequestParam String paperCode,
                                                       HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录"));
            }

            boolean submitted = !examSubmitService.canSubmitPaper(paperCode, examineeId);
            Map<String, Object> result = new HashMap<>();
            result.put("submitted", submitted);
            result.put("paperCode", paperCode);

            return ResponseEntity.ok(ResultDTO.success("检查成功", result));

        } catch (Exception e) {
            logger.error("检查提交状态异常: paperCode={}", paperCode, e);
            return ResponseEntity.ok(ResultDTO.error("检查失败"));
        }
    }

    /**
     * 传统表单提交试卷 - 用于直接页面跳转
     */
    @PostMapping("/submit/form")
    public String submitPaperForm(@RequestParam String paperCode,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                logger.warn("表单提交失败：用户未登录");
                return "redirect:/exam/login";
            }

            logger.info("开始表单提交: examineeId={}, paperCode={}", examineeId, paperCode);

            // 构建提交DTO
            SubmitPaperDTO submitDTO = new SubmitPaperDTO();
            submitDTO.setPaperCode(paperCode);
            // 设置其他必要参数
            submitDTO.setTimeUsed(0); // 可以根据需要计算实际用时

            // 确保session中有paperCode
            session.setAttribute("paperCode", paperCode);
            logger.info("设置session paperCode: {}", paperCode);

            // 检查是否可以提交
            if (!examSubmitService.canSubmitPaper(paperCode, examineeId)) {
                logger.warn("表单提交失败：试卷已提交, paperCode={}, examineeId={}", paperCode, examineeId);
                redirectAttributes.addFlashAttribute("error", "试卷已提交，不能重复提交");
                return "redirect:/exam/paper";
            }

            // 提交试卷
            boolean success = examSubmitService.submitPaper(submitDTO, examineeId);
            logger.info("试卷提交结果: success={}, paperCode={}", success, paperCode);

            if (success) {
                logger.info("考生表单提交试卷成功: examineeId={}, paperCode={}", examineeId, paperCode);

                // 获取paperId进行自动评分
                Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
                if (paperId != null) {
                    logger.info("表单提交后开始自动评分: paperId={}", paperId);
                    boolean gradingSuccess = autoGradeService.autoGradePaper(paperId);
                    logger.info("表单提交后自动评分结果: paperId={}, success={}", paperId, gradingSuccess);

                    if (!gradingSuccess) {
                        logger.warn("自动评分失败，但继续跳转到结果页面: paperId={}", paperId);
                    }
                } else {
                    logger.warn("无法获取paperId，跳过自动评分: paperCode={}", paperCode);
                }

                // 直接重定向到结果页面
                logger.info("重定向到结果页面: /exam/result");
                return "redirect:/exam/result";
            } else {
                logger.error("表单提交失败: paperCode={}, examineeId={}", paperCode, examineeId);
                redirectAttributes.addFlashAttribute("error", "试卷提交失败");
                return "redirect:/exam/paper";
            }

        } catch (Exception e) {
            logger.error("表单提交试卷异常: paperCode={}", paperCode, e);
            redirectAttributes.addFlashAttribute("error", "系统异常，请稍后重试");
            return "redirect:/exam/paper";
        }
    }

    /**
     * 提交试卷确认页面 - GET
     */
    @GetMapping("/submit/confirm")
    public String showSubmitConfirm(@RequestParam String paperCode,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return "redirect:/exam/login";
            }

            if (!examSubmitService.canSubmitPaper(paperCode, examineeId)) {
                redirectAttributes.addFlashAttribute("error", "试卷已提交，不能重复提交");
                return "redirect:/exam/paper";
            }

            Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);

            model.addAttribute("paperId", paperId);
            model.addAttribute("paperCode", paperCode);
            model.addAttribute("examineeName", session.getAttribute("examineeName"));

            return "exam-submit-confirm";

        } catch (Exception e) {
            logger.error("显示提交确认页面异常: paperCode={}", paperCode, e);
            redirectAttributes.addFlashAttribute("error", "系统异常，请稍后重试");
            return "redirect:/exam/paper";
        }
    }

    /**
     * 开始考试 - POST
     */
    @PostMapping("/start")
    @ResponseBody
    public ResponseEntity<ResultDTO> startExam(@RequestParam String paperCode,
                                               HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            boolean success = examSubmitService.startExam(paperCode, examineeId);

            if (success) {
                // 确保paperCode正确存入session
                session.setAttribute("paperCode", paperCode);
                logger.info("考生开始考试: examineeId={}, paperCode={}", examineeId, paperCode);
                return ResponseEntity.ok(ResultDTO.success("考试开始成功"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("开始考试失败"));
            }

        } catch (Exception e) {
            logger.error("开始考试异常: paperCode={}", paperCode, e);
            return ResponseEntity.ok(ResultDTO.error("开始考试失败"));
        }
    }

    /**
     * 获取考试剩余时间
     */
    @GetMapping("/remaining-time")
    @ResponseBody
    public ResponseEntity<ResultDTO> getRemainingTime(@RequestParam String paperCode,
                                                      HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            Long remainingSeconds = examSubmitService.getRemainingTime(paperCode, examineeId);
            return ResponseEntity.ok(ResultDTO.success("获取剩余时间成功", remainingSeconds));

        } catch (Exception e) {
            logger.error("获取剩余时间异常: paperCode={}", paperCode, e);
            return ResponseEntity.ok(ResultDTO.error("获取剩余时间失败"));
        }
    }

    /**
     * 显示考试结果页面 - GET
     */
    @GetMapping("/result")
    public String showExamResult(@RequestParam(required = false) Boolean simple,
                                 @RequestParam(required = false) Boolean force,
                                 @RequestParam(required = false) String paperCode,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                logger.warn("显示考试结果失败: 用户未登录");
                return "redirect:/exam/login";
            }

            // 从session或参数中获取paperCode
            String sessionPaperCode = (String) session.getAttribute("paperCode");
            if (paperCode != null) {
                session.setAttribute("paperCode", paperCode);
                logger.info("使用参数paperCode并更新session: {}", paperCode);
            } else if (sessionPaperCode != null) {
                paperCode = sessionPaperCode;
                logger.info("使用session中的paperCode: {}", paperCode);
            } else {
                logger.warn("显示考试结果失败: 未找到paperCode");
                redirectAttributes.addFlashAttribute("error", "未找到考试信息");
                return "redirect:/exam/paper";
            }

            logger.info("开始加载考试结果: examineeId={}, paperCode={}", examineeId, paperCode);

            Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
            if (paperId == null) {
                logger.warn("显示考试结果失败: 未找到对应的试卷, paperCode={}", paperCode);
                redirectAttributes.addFlashAttribute("error", "试卷不存在或已过期");
                return "redirect:/exam/paper";
            }

            // 获取试卷信息
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                logger.warn("显示考试结果失败: 试卷不存在, paperId={}", paperId);
                redirectAttributes.addFlashAttribute("error", "试卷不存在");
                return "redirect:/exam/paper";
            }

            ExamPaper paper = paperOpt.get();
            logger.info("试卷当前状态: paperId={}, status={}", paperId, paper.getStatus());

            // 权限验证
            boolean hasAccess = paper.getExamineeId().equals(examineeId) &&
                    (paper.getStatus() == 1 || paper.getStatus() == 2);

            if (!hasAccess && !Boolean.TRUE.equals(force)) {
                logger.warn("显示考试结果失败: 无权限查看, paperId={}, examineeId={}", paperId, examineeId);
                redirectAttributes.addFlashAttribute("error", "无权查看该考试结果");
                return "redirect:/exam/paper";
            }

            // 如果试卷未批改，进行自动评分
            if (paper.getStatus() == 1) {
                logger.info("开始自动评分: paperId={}", paperId);
                boolean gradingSuccess = autoGradeService.autoGradePaper(paperId);
                logger.info("自动评分结果: paperId={}, success={}", paperId, gradingSuccess);

                // 重新获取试卷信息
                paperOpt = examPaperRepository.findById(paperId);
                if (paperOpt.isPresent()) {
                    paper = paperOpt.get();
                }
            }

            // 获取考试结果
            ExamResultDTO examResult = autoGradeService.getExamResult(paperId);
            if (examResult == null) {
                logger.warn("显示考试结果失败: 考试结果为空, paperId={}", paperId);
                redirectAttributes.addFlashAttribute("error", "考试结果暂未生成，请稍后查看");
                return "redirect:/exam/paper";
            }

            // 确保分数数据不为空
            if (examResult.getTotalScore() == null) {
                examResult.setTotalScore(paper.getTotalScore() != null ? paper.getTotalScore() : BigDecimal.ZERO);
            }
            if (examResult.getObtainedScore() == null) {
                examResult.setObtainedScore(paper.getObtainedScore() != null ? paper.getObtainedScore() : BigDecimal.ZERO);
            }

            logger.info("成功获取考试结果: paperId={}, 总分={}, 得分={}",
                    paperId, examResult.getTotalScore(), examResult.getObtainedScore());

            model.addAttribute("examResult", examResult);
            model.addAttribute("examineeName", session.getAttribute("examineeName"));

            // 计算正确率和题目统计
            long totalQuestions = examResult.getQuestionResults().size();
            long correctCount = examResult.getQuestionResults().stream()
                    .filter(result -> result.getIsCorrect() != null && result.getIsCorrect())
                    .count();
            long incorrectCount = totalQuestions - correctCount;

            double correctRate = totalQuestions > 0 ?
                    (correctCount * 100.0) / totalQuestions : 0.0;

            model.addAttribute("correctRate", String.format("%.2f", correctRate));
            model.addAttribute("correctCount", correctCount);
            model.addAttribute("incorrectCount", incorrectCount);
            model.addAttribute("totalCount", totalQuestions);

            logger.info("考试结果计算完成: 正确率={}%, 正确题目数={}, 错误题目数={}",
                    correctRate, correctCount, incorrectCount);

            return "exam-result";

        } catch (Exception e) {
            logger.error("显示考试结果异常", e);
            redirectAttributes.addFlashAttribute("error", "获取考试结果失败: " + e.getMessage());
            return "redirect:/exam/paper";
        }
    }

    /**
     * 验证考生是否有权限查看考试结果
     */
    private boolean validateResultAccess(Long paperId, Long examineeId) {
        try {
            Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
            if (!paperOpt.isPresent()) {
                return false;
            }

            ExamPaper paper = paperOpt.get();
            // 只有试卷的考生本人可以查看结果，且试卷状态必须是已提交或已批改
            boolean hasAccess = paper.getExamineeId().equals(examineeId) &&
                    (paper.getStatus() == 1 || paper.getStatus() == 2);

            logger.debug("验证考试结果访问权限: paperId={}, examineeId={}, 试卷考生ID={}, 状态={}, 是否有权限={}",
                    paperId, examineeId, paper.getExamineeId(), paper.getStatus(), hasAccess);

            return hasAccess;
        } catch (Exception e) {
            logger.error("验证考试结果访问权限异常: paperId={}, examineeId={}", paperId, examineeId, e);
            return false;
        }
    }

    /**
     * 获取考试结果API - GET
     */
    @GetMapping("/result/api")
    @ResponseBody
    public ResponseEntity<ResultDTO> getExamResultApi(HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            String paperCode = (String) session.getAttribute("paperCode");
            if (paperCode == null) {
                return ResponseEntity.ok(ResultDTO.error("未找到考试信息"));
            }

            Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
            if (paperId == null) {
                return ResponseEntity.ok(ResultDTO.error("试卷不存在"));
            }

            // 验证访问权限
            if (!validateResultAccess(paperId, examineeId)) {
                return ResponseEntity.ok(ResultDTO.error("无权查看该考试结果"));
            }

            // 关键修复：在获取考试结果前，先进行自动评分
            boolean gradingSuccess = autoGradeService.autoGradePaper(paperId);
            if (!gradingSuccess) {
                logger.warn("自动评分失败: paperId={}", paperId);
                return ResponseEntity.ok(ResultDTO.error("试卷评分失败"));
            }

            ExamResultDTO examResult = autoGradeService.getExamResult(paperId);

            // 验证分数数据
            if (examResult != null) {
                if (examResult.getTotalScore() == null || examResult.getObtainedScore() == null) {
                    // 如果分数为空，从数据库重新获取
                    Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
                    if (paperOpt.isPresent()) {
                        ExamPaper paper = paperOpt.get();
                        if (examResult.getTotalScore() == null) {
                            examResult.setTotalScore(paper.getTotalScore());
                        }
                        if (examResult.getObtainedScore() == null) {
                            examResult.setObtainedScore(paper.getObtainedScore());
                        }
                    }
                }
            }

            return ResponseEntity.ok(ResultDTO.success("获取结果成功", examResult));

        } catch (Exception e) {
            logger.error("获取考试结果API异常", e);
            return ResponseEntity.ok(ResultDTO.error("获取考试结果失败"));
        }
    }

    /**
     * 处理自动交卷后的重定向 - GET
     * 这个接口用于在前端检测到自动交卷后进行页面跳转
     */
    @GetMapping("/auto-submit/redirect")
    public String handleAutoSubmitRedirect(@RequestParam String paperCode,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return "redirect:/exam/login";
            }

            Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
            if (paperId == null) {
                redirectAttributes.addFlashAttribute("error", "试卷不存在");
                return "redirect:/exam/paper";
            }

            // 检查试卷是否已提交（自动交卷后状态应该是1）
            if (examSubmitService.canSubmitPaper(paperCode, examineeId)) {
                // 如果还可以提交，说明自动交卷可能失败了
                redirectAttributes.addFlashAttribute("error", "试卷提交异常，请手动提交");
                return "redirect:/exam/paper";
            }

            // 关键修复：在重定向到结果页面之前，先进行自动评分
            boolean gradingSuccess = autoGradeService.autoGradePaper(paperId);
            if (!gradingSuccess) {
                logger.warn("自动评分失败: paperId={}", paperId);
                redirectAttributes.addFlashAttribute("error", "试卷评分失败，请稍后查看");
                return "redirect:/exam/paper";
            }

            // 重定向到结果页面
            return "redirect:/exam/result";

        } catch (Exception e) {
            logger.error("自动交卷重定向异常: paperCode={}", paperCode, e);
            redirectAttributes.addFlashAttribute("error", "系统异常，请稍后重试");
            return "redirect:/exam/paper";
        }
    }

    /**
     * 手动触发重新评分 - 用于调试和修复数据
     */
    @PostMapping("/result/regrade")
    @ResponseBody
    public ResponseEntity<ResultDTO> reGradePaper(@RequestParam String paperCode,
                                                  HttpSession session) {
        try {
            Long examineeId = (Long) session.getAttribute("examineeId");
            if (examineeId == null) {
                return ResponseEntity.ok(ResultDTO.error("未登录或会话已过期"));
            }

            Long paperId = examSubmitService.getPaperIdByCode(paperCode, examineeId);
            if (paperId == null) {
                return ResponseEntity.ok(ResultDTO.error("试卷不存在"));
            }

            // 验证权限
            if (!validateResultAccess(paperId, examineeId)) {
                return ResponseEntity.ok(ResultDTO.error("无权操作该试卷"));
            }

            logger.info("手动触发重新评分: paperId={}", paperId);
            boolean success = autoGradeService.autoGradePaper(paperId);

            if (success) {
                // 获取评分后的结果
                Optional<ExamPaper> paperOpt = examPaperRepository.findById(paperId);
                if (paperOpt.isPresent()) {
                    ExamPaper paper = paperOpt.get();
                    return ResponseEntity.ok(ResultDTO.success("重新评分成功",
                            String.format("总分: %s, 得分: %s", paper.getTotalScore(), paper.getObtainedScore())));
                }
                return ResponseEntity.ok(ResultDTO.success("重新评分完成"));
            } else {
                return ResponseEntity.ok(ResultDTO.error("重新评分失败"));
            }

        } catch (Exception e) {
            logger.error("重新评分异常: paperCode={}", paperCode, e);
            return ResponseEntity.ok(ResultDTO.error("重新评分失败"));
        }
    }
}