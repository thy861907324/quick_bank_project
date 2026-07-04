package com.quickbank.payment.repository;

import com.quickbank.payment.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

    Optional<Refund> findByRefundNo(String refundNo);

    List<Refund> findByOrderNo(String orderNo);

    List<Refund> findByUserId(String userId);

    List<Refund> findByRefundStatus(String refundStatus);

    List<Refund> findByAuditStatus(String auditStatus);

    @Query("SELECT r FROM Refund r WHERE r.orderNo = :orderNo ORDER BY r.applyTime DESC")
    List<Refund> findRefundsByOrderNo(@Param("orderNo") String orderNo);

    @Query("SELECT r FROM Refund r WHERE r.refundNo = :refundNo AND r.status = 'ACTIVE'")
    Optional<Refund> findActiveRefundByRefundNo(@Param("refundNo") String refundNo);

    @Query("SELECT SUM(r.refundAmount) FROM Refund r WHERE r.orderNo = :orderNo AND r.refundStatus = 'SUCCESS'")
    java.math.BigDecimal sumRefundedAmount(@Param("orderNo") String orderNo);

    @Query("SELECT r FROM Refund r WHERE r.auditStatus = 'PENDING' ORDER BY r.applyTime ASC")
    List<Refund> findPendingAuditRefunds();

    @Query("SELECT r FROM Refund r WHERE r.refundStatus = 'PROCESSING' AND r.retryCount < r.maxRetryCount ORDER BY r.applyTime ASC")
    List<Refund> findPendingRefunds();

    boolean existsByRefundNo(String refundNo);
}