package com.exam.service;

import com.exam.dto.LoginDTO;
import com.exam.dto.LoginResultDTO;
import com.exam.entity.Examinee;
import com.exam.repository.ExamineeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LoginService {

    private static final Logger logger = LoggerFactory.getLogger(LoginService.class);

    @Autowired
    private ExamineeRepository examineeRepository;

    @Autowired
    private PaperGenerateService paperGenerateService;

    /**
     * 考生登录处理
     */
    @Transactional
    public LoginResultDTO login(LoginDTO loginDTO) {
        try {
            String examineeNumber = loginDTO.getExamineeNumber();
            String name = loginDTO.getName();

            logger.info("考生登录请求: 姓名={}, 编号={}", name, examineeNumber);

            // 1. 检查是否存在相同考生编号的未删除记录，如果存在则逻辑删除
            Optional<Examinee> existingExaminee = examineeRepository.findByExamineeNumberAndNotDeleted(examineeNumber);
            if (existingExaminee.isPresent()) {
                logger.info("发现已存在的考生记录，进行逻辑删除: {}", examineeNumber);
                examineeRepository.markDeletedByExamineeNumber(examineeNumber);
            }

            // 2. 创建新的考生记录
            Examinee newExaminee = new Examinee(name, examineeNumber);
            Examinee savedExaminee = examineeRepository.save(newExaminee);
            logger.info("创建新的考生记录: ID={}, 编号={}", savedExaminee.getId(), examineeNumber);

            // 3. 生成试卷
            String paperCode = paperGenerateService.generatePaper(savedExaminee);

            if (paperCode == null || paperCode.isEmpty()) {
                logger.error("试卷生成失败，考生ID: {}", savedExaminee.getId());
                throw new RuntimeException("试卷生成失败");
            }

            logger.info("考生登录成功: ID={}, 编号={}, 试卷编号={}",
                    savedExaminee.getId(), examineeNumber, paperCode);

            return LoginResultDTO.success("登录成功", paperCode, savedExaminee.getId());

        } catch (Exception e) {
            logger.error("考生登录处理异常: {}", e.getMessage(), e);
            // 事务会自动回滚
            return LoginResultDTO.error("登录失败，请稍后重试");
        }
    }
    /**
     * 验证登录参数
     */
    public String validateLogin(LoginDTO loginDTO) {
        if (loginDTO == null) {
            return "登录信息不能为空";
        }

        if (loginDTO.getName() == null || loginDTO.getName().trim().isEmpty()) {
            return "考生姓名不能为空";
        }

        if (loginDTO.getExamineeNumber() == null || loginDTO.getExamineeNumber().trim().isEmpty()) {
            return "考生编号不能为空";
        }

        if (loginDTO.getName().trim().length() > 50) {
            return "考生姓名长度不能超过50个字符";
        }

        if (loginDTO.getExamineeNumber().trim().length() > 20) {
            return "考生编号长度不能超过20个字符";
        }

        return null; // 验证通过
    }
}