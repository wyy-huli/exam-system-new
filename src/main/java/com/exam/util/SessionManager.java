package com.exam.util;

import org.springframework.stereotype.Component;

import javax.servlet.http.HttpSession;

@Component
public class SessionManager {

    private static final String EXAMINEE_ID = "examineeId";
    private static final String EXAMINEE_NAME = "examineeName";
    private static final String PAPER_CODE = "paperCode";
    private static final String CURRENT_PAPER_ID = "currentPaperId";

    /**
     * 设置考生会话信息
     */
    public static void setExamineeSession(HttpSession session, Long examineeId, String examineeName) {
        session.setAttribute(EXAMINEE_ID, examineeId);
        session.setAttribute(EXAMINEE_NAME, examineeName);
    }

    /**
     * 设置考试会话信息
     */
    public static void setExamSession(HttpSession session, String paperCode, Long paperId) {
        session.setAttribute(PAPER_CODE, paperCode);
        if (paperId != null) {
            session.setAttribute(CURRENT_PAPER_ID, paperId);
        }
    }

    /**
     * 获取考生ID
     */
    public static Long getExamineeId(HttpSession session) {
        return (Long) session.getAttribute(EXAMINEE_ID);
    }

    /**
     * 获取试卷代码
     */
    public static String getPaperCode(HttpSession session) {
        return (String) session.getAttribute(PAPER_CODE);
    }

    /**
     * 清除考试会话信息
     */
    public static void clearExamSession(HttpSession session) {
        session.removeAttribute(PAPER_CODE);
        session.removeAttribute(CURRENT_PAPER_ID);
    }

    /**
     * 清除所有会话信息
     */
    public static void clearAllSession(HttpSession session) {
        session.invalidate();
    }
}