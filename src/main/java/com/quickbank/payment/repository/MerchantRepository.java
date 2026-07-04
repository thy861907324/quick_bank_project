package com.quickbank.payment.repository;

import com.quickbank.payment.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    Optional<Merchant> findByMerchantId(String merchantId);

    Optional<Merchant> findByMerchantName(String merchantName);

    List<Merchant> findByStatus(String status);

    @Query("SELECT m FROM Merchant m WHERE m.merchantId = :merchantId AND m.status = 'ACTIVE'")
    Optional<Merchant> findActiveMerchantByMerchantId(@Param("merchantId") String merchantId);

    boolean existsByMerchantId(String merchantId);

    boolean existsByMerchantName(String merchantName);
}