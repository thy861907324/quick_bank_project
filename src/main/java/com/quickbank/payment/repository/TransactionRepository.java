package com.quickbank.payment.repository;

import com.quickbank.payment.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionNo(String transactionNo);

    List<Transaction> findByOrderNo(String orderNo);

    List<Transaction> findByUserId(String userId);

    List<Transaction> findByTransactionType(String transactionType);

    List<Transaction> findByTransactionStatus(String transactionStatus);

    @Query("SELECT t FROM Transaction t WHERE t.orderNo = :orderNo AND t.transactionType = 'PAYMENT' ORDER BY t.createTime DESC")
    Optional<Transaction> findLatestPaymentByOrderNo(@Param("orderNo") String orderNo);

    @Query("SELECT t FROM Transaction t WHERE t.transactionNo = :transactionNo AND t.status = 'ACTIVE'")
    Optional<Transaction> findActiveTransactionByTransactionNo(@Param("transactionNo") String transactionNo);

    @Query("SELECT t FROM Transaction t WHERE t.transactionStatus = 'PROCESSING' AND t.retryCount < t.maxRetryCount ORDER BY t.createTime ASC")
    List<Transaction> findPendingTransactions();

    boolean existsByTransactionNo(String transactionNo);
}