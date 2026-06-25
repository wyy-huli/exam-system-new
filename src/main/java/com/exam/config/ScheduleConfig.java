package com.exam.config;

import com.exam.service.ExamSubmitService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;


@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
public class ScheduleConfig {

    @Autowired
    private ExamSubmitService examSubmitService;
    private static final Logger log = LoggerFactory.getLogger(ScheduleConfig.class);

    /**
     * 每30秒检查一次超时试卷
     */
    @Scheduled(cron = "*/30 * * * * ?")
    public void autoSubmitTimeoutPapers() {
        try {
            log.debug("开始检查超时试卷...");
            examSubmitService.processTimeoutPapers();
        } catch (Exception e) {
            log.error("自动提交超时试卷任务执行失败", e);
        }
    }
}