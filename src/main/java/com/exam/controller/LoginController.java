package com.exam.controller;

import com.exam.dto.LoginDTO;
import com.exam.dto.LoginResultDTO;
import com.exam.service.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private LoginService loginService;

    /**
     * 根路径重定向到登录页面
     */
    @GetMapping("/")
    public String rootRedirect() {
        logger.info("根路径重定向到登录页面");
        return "redirect:/login";
    }

    /**
     * 显示登录页面
     */
    @GetMapping("/login")
    public String showLoginPage(Model model) {
        logger.info("显示登录页面");
        if (!model.containsAttribute("loginDTO")) {
            model.addAttribute("loginDTO", new LoginDTO());
        }
        return "login";
    }

    /**
     * 处理登录请求
     */
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginDTO loginDTO,
                        BindingResult bindingResult,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        logger.info("处理登录请求: 姓名={}, 编号={}", loginDTO.getName(), loginDTO.getExamineeNumber());

        // 1. 参数验证
        if (bindingResult.hasErrors()) {
            logger.warn("登录参数验证失败: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("error", "请填写正确的登录信息");
            redirectAttributes.addFlashAttribute("loginDTO", loginDTO);
            return "redirect:/login";
        }

        // 2. 业务验证
        String validationError = loginService.validateLogin(loginDTO);
        if (validationError != null) {
            logger.warn("登录业务验证失败: {}", validationError);
            redirectAttributes.addFlashAttribute("error", validationError);
            redirectAttributes.addFlashAttribute("loginDTO", loginDTO);
            return "redirect:/login";
        }

        // 3. 处理登录逻辑
        LoginResultDTO loginResult = loginService.login(loginDTO);

        if (!loginResult.isSuccess()) {
            logger.warn("登录处理失败: {}", loginResult.getMessage());
            redirectAttributes.addFlashAttribute("error", loginResult.getMessage());
            redirectAttributes.addFlashAttribute("loginDTO", loginDTO);
            return "redirect:/login";
        }

        // 4. 登录成功，设置会话信息
        session.setAttribute("examineeId", loginResult.getExamineeId());
        session.setAttribute("examineeName", loginDTO.getName());
        session.setAttribute("examineeNumber", loginDTO.getExamineeNumber());
        session.setAttribute("paperCode", loginResult.getPaperCode());
        session.setMaxInactiveInterval(3600); // 会话超时时间1小时

        logger.info("考生登录成功，跳转到考试页面: 考生ID={}, 试卷编号={}",
                loginResult.getExamineeId(), loginResult.getPaperCode());

        // 5. 重定向到考试页面
        return "redirect:/exam/paper";
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        String examineeNumber = (String) session.getAttribute("examineeNumber");
        logger.info("考生退出登录: {}", examineeNumber);

        session.invalidate(); // 清除会话
        return "redirect:/login";
    }
}