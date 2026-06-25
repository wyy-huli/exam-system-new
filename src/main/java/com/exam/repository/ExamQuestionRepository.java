package com.exam.repository;

import com.exam.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {
//
//    /**
//     * 根据试卷ID查找所有题目
//     */
//    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.isDeleted = 0 ORDER BY eq.questionOrder")
//    List<ExamQuestion> findByPaperId(@Param("paperId") Long paperId);
//
//    /**
//     * 根据试卷ID和题目类型查找题目
//     */
//    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.questionType = :questionType AND eq.isDeleted = 0 ORDER BY eq.questionOrder")
//    List<ExamQuestion> findByPaperIdAndQuestionType(@Param("paperId") Long paperId, @Param("questionType") Integer questionType);
//
//    /**
//     * 根据试卷ID查找已答题目的数量
//     */
//    @Query("SELECT COUNT(eq) FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.isAnswered = 1 AND eq.isDeleted = 0")
//    long countAnsweredQuestions(@Param("paperId") Long paperId);
//
//    /**
//     * 更新考生答案
//     */
//    @Modifying
//    @Transactional
//    @Query("UPDATE ExamQuestion eq SET eq.candidateAnswer = :candidateAnswer, eq.isAnswered = 1 WHERE eq.id = :id AND eq.paperId = :paperId")
//    int updateCandidateAnswer(@Param("id") Long id, @Param("paperId") Long paperId, @Param("candidateAnswer") String candidateAnswer);
//
//    /**
//     * 批量保存题目
//     */
//    @Transactional
//    default void saveAllQuestions(List<ExamQuestion> questions) {
//        saveAll(questions);
//    }

    /**
     * 根据试卷ID查找所有题目
     */
    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.isDeleted = 0 ORDER BY eq.questionOrder")
    List<ExamQuestion> findByPaperId(@Param("paperId") Long paperId);

    /**
     * 根据试卷ID和题目类型查找题目
     */
    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.questionType = :questionType AND eq.isDeleted = 0 ORDER BY eq.questionOrder")
    List<ExamQuestion> findByPaperIdAndQuestionType(@Param("paperId") Long paperId, @Param("questionType") Integer questionType);

    /**
     * 根据试卷ID查找已答题目的数量
     */
    @Query("SELECT COUNT(eq) FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.isAnswered = 1 AND eq.isDeleted = 0")
    long countAnsweredQuestions(@Param("paperId") Long paperId);

    /**
     * 更新考生答案 - 原有方法保持兼容
     */
    @Modifying
    @Transactional
    @Query("UPDATE ExamQuestion eq SET eq.candidateAnswer = :candidateAnswer, eq.isAnswered = 1 WHERE eq.id = :id AND eq.paperId = :paperId")
    int updateCandidateAnswer(@Param("id") Long id, @Param("paperId") Long paperId, @Param("candidateAnswer") String candidateAnswer);

    /**
     * 更新考生答案和答题时间 - 新增方法
     */
    @Modifying
    @Transactional
    @Query("UPDATE ExamQuestion eq SET eq.candidateAnswer = :candidateAnswer, eq.isAnswered = 1, eq.timeUsed = :timeUsed WHERE eq.id = :id AND eq.paperId = :paperId")
    int updateCandidateAnswerWithTime(@Param("id") Long id, @Param("paperId") Long paperId, @Param("candidateAnswer") String candidateAnswer, @Param("timeUsed") Integer timeUsed);

    /**
     * 批量保存题目
     */
    @Transactional
    default void saveAllQuestions(List<ExamQuestion> questions) {
        saveAll(questions);
    }

    /**
     * 根据试卷ID和题目ID查询考试题目
     */
    @Query("SELECT eq FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.questionId = :questionId")
    ExamQuestion findByPaperIdAndQuestionId(@Param("paperId") Long paperId,
                                            @Param("questionId") Long questionId);

    /**
     * 根据试卷ID查询所有题目
     */
    List<ExamQuestion> findByPaperIdOrderByQuestionOrder(Long paperId);

    /**
     * 根据试卷ID查询已答题目的数量
     */
    @Query("SELECT COUNT(eq) FROM ExamQuestion eq WHERE eq.paperId = :paperId AND eq.isAnswered = 1")
    Long countAnsweredQuestionsByPaperId(@Param("paperId") Long paperId);
}