package com.quickbank.payment.repository;

import com.quickbank.payment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserId(String userId);

    Optional<User> findByMobile(String mobile);

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.userId = :userId AND u.status = 'ACTIVE'")
    Optional<User> findActiveUserByUserId(@Param("userId") String userId);

    @Query("SELECT u FROM User u WHERE u.mobile = :mobile AND u.status = 'ACTIVE'")
    Optional<User> findActiveUserByMobile(@Param("mobile") String mobile);

    boolean existsByUserId(String userId);

    boolean existsByMobile(String mobile);

    boolean existsByIdCard(String idCard);
}