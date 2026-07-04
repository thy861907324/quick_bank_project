package com.quickbank.payment.repository;

import com.quickbank.payment.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(String userId);

    List<UserRole> findByRoleCode(String roleCode);

    @Query("SELECT ur.roleCode FROM UserRole ur WHERE ur.userId = :userId")
    List<String> findRoleCodesByUserId(@Param("userId") String userId);

    boolean existsByUserIdAndRoleCode(String userId, String roleCode);
}