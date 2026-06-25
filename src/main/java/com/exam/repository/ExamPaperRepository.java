package com.exam.repository;

import com.exam.entity.ExamPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {

    /**
     * 根据试卷编号查找试卷
     */
    Optional<ExamPaper> findByPaperCode(String paperCode);

    /**
     * 根据考生ID查找未删除的试卷
     */
    @Query("SELECT ep FROM ExamPaper ep WHERE ep.examineeId = :examineeId AND ep.isDeleted = 0")
    List<ExamPaper> findByExamineeIdAndNotDeleted(@Param("examineeId") Long examineeId);

    /**
     * 根据考生ID和状态查找试卷
     */
    @Query("SELECT ep FROM ExamPaper ep WHERE ep.examineeId = :examineeId AND ep.status = :status AND ep.isDeleted = 0")
    List<ExamPaper> findByExamineeIdAndStatus(@Param("examineeId") Long examineeId, @Param("status") Integer status);

    /**
     * 检查试卷编号是否存在
     */
    boolean existsByPaperCode(String paperCode);

    /**
     * 根据试卷编号和状态查找试卷
     */
    @Query("SELECT ep FROM ExamPaper ep WHERE ep.paperCode = :paperCode AND ep.status = :status AND ep.isDeleted = 0")
    Optional<ExamPaper> findByPaperCodeAndStatus(@Param("paperCode") String paperCode, @Param("status") Integer status);

    /**
     * 根据状态查找试卷
     */
    List<ExamPaper> findByStatus(Integer status);

    /**
     * 查找进行中的试卷
     */
    @Query("SELECT ep FROM ExamPaper ep WHERE ep.status = 0 AND ep.isDeleted = 0")
    List<ExamPaper> findOngoingPapers();

    /**
     * 根据paperCode和examineeId查询试卷
     */
    Optional<ExamPaper> findByPaperCodeAndExamineeId(String paperCode, Long examineeId);

    /**
     * 使用行锁查询试卷
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ExamPaper p WHERE p.id = :id")
    Optional<ExamPaper> findWithLockingById(@Param("id") Long id);

    /**
     * 查找超时的试卷
     */
    @Query("SELECT p FROM ExamPaper p WHERE p.status = 0 " +
            "AND p.startTime IS NOT NULL " +
            "AND p.timeLimit IS NOT NULL " +
            "AND FUNCTION('TIMESTAMPDIFF', SECOND, p.startTime, CURRENT_TIMESTAMP) > p.timeLimit")
    List<ExamPaper> findTimeoutPapers();
}