package com.quickbank.payment.config;

import com.quickbank.payment.entity.Role;
import com.quickbank.payment.entity.User;
import com.quickbank.payment.repository.RoleRepository;
import com.quickbank.payment.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initializeRoles();
        initializeAdminUser();
    }

    private void initializeRoles() {
        if (!roleRepository.existsByRoleCode("ADMIN")) {
            roleRepository.save(Role.builder()
                    .roleCode("ADMIN")
                    .roleName("管理员")
                    .roleDesc("系统管理员")
                    .status("ACTIVE")
                    .build());
            logger.info("初始化角色: ADMIN");
        }

        if (!roleRepository.existsByRoleCode("USER")) {
            roleRepository.save(Role.builder()
                    .roleCode("USER")
                    .roleName("普通用户")
                    .roleDesc("普通用户")
                    .status("ACTIVE")
                    .build());
            logger.info("初始化角色: USER");
        }

        if (!roleRepository.existsByRoleCode("MERCHANT")) {
            roleRepository.save(Role.builder()
                    .roleCode("MERCHANT")
                    .roleName("商户")
                    .roleDesc("商户用户")
                    .status("ACTIVE")
                    .build());
            logger.info("初始化角色: MERCHANT");
        }
    }

    private void initializeAdminUser() {
        if (!userRepository.existsByUserId("admin")) {
            userRepository.save(User.builder()
                    .userId("admin")
                    .realName("管理员")
                    .idCard("110101199001011234")
                    .mobile("13800138000")
                    .email("admin@quickbank.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .status("ACTIVE")
                    .authLevel("LEVEL3")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build());
            logger.info("初始化管理员用户: admin");
        }
    }
}