package com.exam.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
public class DatabaseHealthCheck {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthCheck.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void checkDatabaseConnection() {
        try {
            jdbcTemplate.execute("SELECT 1");
            logger.info("数据库连接测试成功");
        } catch (Exception e) {
            logger.error("数据库连接测试失败: {}", e.getMessage());
        }
    }
}