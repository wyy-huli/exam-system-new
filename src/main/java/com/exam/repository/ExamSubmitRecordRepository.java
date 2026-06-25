package com.exam.repository;

import com.exam.entity.ExamSubmitRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamSubmitRecordRepository extends JpaRepository<ExamSubmitRecord, Long> {

    /**
     * 检查是否存在提交记录
     */
    boolean existsByPaperIdAndSubmitStatus(Long paperId, Integer submitStatus);

    /**
     * 根据试卷ID删除记录
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM ExamSubmitRecord r WHERE r.paperId = :paperId")
    void deleteByPaperId(@Param("paperId") Long paperId);

    /**
     * 根据提交令牌删除记录
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM ExamSubmitRecord r WHERE r.submitToken = :submitToken")
    void deleteBySubmitToken(@Param("submitToken") String submitToken);

    /**
     * 根据试卷ID查找记录
     */
    Optional<ExamSubmitRecord> findByPaperId(Long paperId);


    /**
     * 根据提交状态查找记录
     */
    List<ExamSubmitRecord> findBySubmitStatus(Integer submitStatus);

}