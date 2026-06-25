package com.exam.controller;

import com.exam.dto.PaperDTO;
import com.exam.service.ExamAnswerService;
import com.exam.service.PaperGenerateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;

@Controller
@RequestMapping("/exam")
public class ExamController {

    private static final Logger logger = LoggerFactory.getLogger(ExamController.class);

    @Autowired
    private PaperGenerateService paperGenerateService;

    @Autowired
    private ExamAnswerService examAnswerService;

    /**
     * 显示考试试卷页面
     */
    @GetMapping("/paper")
    public String showExamPaper(HttpSession session, Model model) {
        try {
            // 检查登录状态
            Long examineeId = (Long) session.getAttribute("examineeId");
            String paperCode = (String) session.getAttribute("paperCode");

            if (examineeId == null || paperCode == null) {
                logger.warn("未登录访问考试页面");
                return "redirect:/exam/login";
            }

            // 获取试卷详情
            PaperDTO paperDTO = paperGenerateService.getPaperByCode(paperCode);

            // 确保questions列表不为null
            if (paperDTO.getQuestions() == null) {
                paperDTO.setQuestions(new ArrayList<>());
            }

            // 设置模型数据
            model.addAttribute("paper", paperDTO);
            model.addAttribute("examineeName", session.getAttribute("examineeName"));
            model.addAttribute("totalQuestions", paperDTO.getQuestions().size());

            // 计算已答题数量
            long answeredCount = 0;
            if (!paperDTO.getQuestions().isEmpty()) {
                answeredCount = examAnswerService.getAnsweredCount(paperDTO.getQuestions().get(0).getPaperId());
            }
            model.addAttribute("answeredCount", answeredCount);

            logger.info("显示考试试卷: paperCode={}, examineeId={}, 已答题={}/{}",
                    paperCode, examineeId, answeredCount, paperDTO.getQuestions().size());

            return "exam-paper";

        } catch (Exception e) {
            logger.error("显示考试试卷失败", e);
            model.addAttribute("error", "加载试卷失败，请重新登录");
            return "redirect:/exam/login";
        }
    }

    /**
     * 检查题库状态
     */
    @GetMapping("/check/question-bank")
    public String checkQuestionBank(Model model) {
        try {
            boolean sufficient = paperGenerateService.checkQuestionBankSufficient();
            model.addAttribute("sufficient", sufficient);
            model.addAttribute("message", sufficient ? "题库题目充足" : "题库题目不足，请补充题目");

            return "admin/question-bank-status";

        } catch (Exception e) {
            logger.error("检查题库状态失败", e);
            model.addAttribute("error", "检查题库状态失败");
            return "error";
        }
    }
}