package com.exam;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class ExamSystemApplication extends SpringBootServletInitializer {
    private static final Logger logger = LoggerFactory.getLogger(ExamSystemApplication.class);

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ExamSystemApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(ExamSystemApplication.class, args);
        logger.info("数据比武系统启动成功！");
    }
}