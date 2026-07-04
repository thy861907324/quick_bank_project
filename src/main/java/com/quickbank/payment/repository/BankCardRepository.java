package com.quickbank.payment.repository;

import com.quickbank.payment.entity.BankCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankCardRepository extends JpaRepository<BankCard, Long> {

    Optional<BankCard> findByContractNo(String contractNo);

    Optional<BankCard> findByCardNo(String cardNo);

    List<BankCard> findByUserId(String userId);

    List<BankCard> findByUserIdAndStatus(String userId, String status);

    @Query("SELECT bc FROM BankCard bc WHERE bc.userId = :userId AND bc.status = 'ACTIVE' AND bc.contractStatus = 'ACTIVE'")
    List<BankCard> findActiveCardsByUserId(@Param("userId") String userId);

    @Query("SELECT bc FROM BankCard bc WHERE bc.contractNo = :contractNo AND bc.status = 'ACTIVE' AND bc.contractStatus = 'ACTIVE'")
    Optional<BankCard> findActiveCardByContractNo(@Param("contractNo") String contractNo);

    @Query("SELECT bc FROM BankCard bc WHERE bc.cardNo = :cardNo AND bc.userId = :userId")
    Optional<BankCard> findByCardNoAndUserId(@Param("cardNo") String cardNo, @Param("userId") String userId);

    boolean existsByContractNo(String contractNo);

    boolean existsByCardNo(String cardNo);

    @Modifying
    @Query("UPDATE BankCard bc SET bc.isDefault = false WHERE bc.userId = :userId AND bc.isDefault = true")
    void clearDefaultCard(@Param("userId") String userId);

    @Modifying
    @Query("UPDATE BankCard bc SET bc.contractStatus = 'EXPIRED' WHERE bc.contractExpireTime < :now AND bc.contractStatus = 'ACTIVE'")
    void expireContracts(@Param("now") LocalDateTime now);
}