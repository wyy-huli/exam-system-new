package com.exam.repository;

import com.exam.entity.QuestionBank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionBankRepository extends JpaRepository<QuestionBank, Long> {

    /**
     * 根据题目类型随机获取指定数量的题目
     */
    @Query(value = "SELECT * FROM question_bank WHERE question_type = :questionType AND is_deleted = 0 ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<QuestionBank> findRandomByQuestionType(@Param("questionType") Integer questionType, @Param("count") Integer count);

    /**
     * 根据题目类型查找所有题目
     */
    List<QuestionBank> findByQuestionTypeAndIsDeleted(Integer questionType, Integer isDeleted);

    /**
     * 统计各类型题目数量
     */
    @Query("SELECT COUNT(q) FROM QuestionBank q WHERE q.questionType = :questionType AND q.isDeleted = 0")
    long countByQuestionType(@Param("questionType") Integer questionType);
}