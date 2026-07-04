package com.quickbank.payment.repository;

import com.quickbank.payment.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    List<OperationLog> findByOperatorId(String operatorId);

    List<OperationLog> findByOperationType(String operationType);

    List<OperationLog> findByTargetId(String targetId);

    @Query("SELECT o FROM OperationLog o WHERE o.operationTime BETWEEN :startTime AND :endTime ORDER BY o.operationTime DESC")
    List<OperationLog> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT o FROM OperationLog o WHERE o.operatorId = :operatorId AND o.operationTime BETWEEN :startTime AND :endTime ORDER BY o.operationTime DESC")
    List<OperationLog> findByOperatorIdAndTimeRange(@Param("operatorId") String operatorId, 
                                                     @Param("startTime") LocalDateTime startTime, 
                                                     @Param("endTime") LocalDateTime endTime);

    @Query("SELECT o FROM OperationLog o WHERE o.operationModule = :module ORDER BY o.operationTime DESC")
    Page<OperationLog> findByModule(@Param("module") String module, Pageable pageable);

    @Query("SELECT o FROM OperationLog o WHERE o.operationResult = 'FAILED' ORDER BY o.operationTime DESC")
    List<OperationLog> findFailedOperations();
}