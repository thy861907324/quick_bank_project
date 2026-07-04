package com.quickbank.payment.repository;

import com.quickbank.payment.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Optional<Order> findByTradeNo(String tradeNo);

    List<Order> findByUserId(String userId);

    List<Order> findByUserIdAndPaymentStatus(String userId, String paymentStatus);

    List<Order> findByPaymentStatus(String paymentStatus);

    @Query("SELECT o FROM Order o WHERE o.orderNo = :orderNo AND o.status = 'ACTIVE'")
    Optional<Order> findActiveOrderByOrderNo(@Param("orderNo") String orderNo);

    @Query("SELECT o FROM Order o WHERE o.tradeNo = :tradeNo AND o.status = 'ACTIVE'")
    Optional<Order> findActiveOrderByTradeNo(@Param("tradeNo") String tradeNo);

    @Query("SELECT o FROM Order o WHERE o.userId = :userId AND o.status = 'ACTIVE' ORDER BY o.createTime DESC")
    List<Order> findActiveOrdersByUserId(@Param("userId") String userId);

    @Query("SELECT o FROM Order o WHERE o.timeoutTime < :now AND o.paymentStatus = 'INIT' AND o.status = 'ACTIVE'")
    List<Order> findTimeoutOrders(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE Order o SET o.paymentStatus = 'TIMEOUT' WHERE o.timeoutTime < :now AND o.paymentStatus = 'INIT' AND o.status = 'ACTIVE'")
    void timeoutOrders(@Param("now") LocalDateTime now);

    @Query("SELECT SUM(o.actualAmount) FROM Order o WHERE o.userId = :userId AND o.paymentStatus = 'SUCCESS' AND o.createTime BETWEEN :startTime AND :endTime")
    java.math.BigDecimal sumDailyPaymentAmount(@Param("userId") String userId, 
                                                @Param("startTime") LocalDateTime startTime, 
                                                @Param("endTime") LocalDateTime endTime);

    boolean existsByOrderNo(String orderNo);
}