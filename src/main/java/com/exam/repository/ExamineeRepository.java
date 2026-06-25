package com.exam.repository;


import com.exam.entity.Examinee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamineeRepository extends JpaRepository<Examinee, Long> {

    /**
     * 根据考生编号查找未删除的考生
     */
    @Query("SELECT e FROM Examinee e WHERE e.examineeNumber = :examineeNumber AND e.isDeleted = 0")
    Optional<Examinee> findByExamineeNumberAndNotDeleted(@Param("examineeNumber") String examineeNumber);

    /**
     * 根据考生编号查找考生（包括已删除的）
     */
    Optional<Examinee> findByExamineeNumber(String examineeNumber);

    /**
     * 查找所有未删除的考生
     */
    List<Examinee> findByIsDeleted(Integer isDeleted);

    /**
     * 逻辑删除指定考生编号的所有记录
     */
    @Modifying
    @Transactional
    @Query("UPDATE Examinee e SET e.isDeleted = 1, e.updateTime = CURRENT_TIMESTAMP WHERE e.examineeNumber = :examineeNumber AND e.isDeleted = 0")
    int markDeletedByExamineeNumber(@Param("examineeNumber") String examineeNumber);

    /**
     * 检查考生编号是否存在（包括已删除的）
     */
    boolean existsByExamineeNumber(String examineeNumber);

    /**
     * 检查考生编号是否存在且未删除
     */
    @Query("SELECT COUNT(e) > 0 FROM Examinee e WHERE e.examineeNumber = :examineeNumber AND e.isDeleted = 0")
    boolean existsByExamineeNumberAndNotDeleted(@Param("examineeNumber") String examineeNumber);
}