CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户唯一标识',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(64) COMMENT '真实姓名',
    `phone` VARCHAR(64) COMMENT '手机号(加密存储)',
    `email` VARCHAR(128) COMMENT '邮箱(加密存储)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code` VARCHAR(64) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(64) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) COMMENT '角色描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS `sys_merchant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商户ID',
    `merchant_id` VARCHAR(64) NOT NULL COMMENT '商户唯一标识',
    `merchant_name` VARCHAR(128) NOT NULL COMMENT '商户名称',
    `merchant_code` VARCHAR(64) NOT NULL COMMENT '商户编码',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `public_key` TEXT COMMENT '商户公钥',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_merchant_id` (`merchant_id`),
    UNIQUE KEY `uk_merchant_code` (`merchant_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户表';

CREATE TABLE IF NOT EXISTS `biz_bank_card` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `card_id` VARCHAR(64) NOT NULL COMMENT '银行卡唯一标识',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
    `contract_no` VARCHAR(64) NOT NULL COMMENT '签约号',
    `card_no` VARCHAR(128) NOT NULL COMMENT '卡号(加密存储)',
    `card_type` VARCHAR(32) NOT NULL COMMENT '卡类型: DEBIT-借记卡, CREDIT-信用卡',
    `bank_code` VARCHAR(32) NOT NULL COMMENT '银行编码',
    `bank_name` VARCHAR(64) COMMENT '银行名称',
    `phone` VARCHAR(64) COMMENT '预留手机号(加密存储)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-未激活, 1-正常, 2-冻结, 3-注销',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_card_id` (`card_id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='银行卡表';

CREATE TABLE IF NOT EXISTS `biz_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
    `contract_no` VARCHAR(64) NOT NULL COMMENT '签约号',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '订单金额',
    `currency` VARCHAR(16) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态: PENDING-待支付, SUCCESS-成功, FAILED-失败, CANCELLED-已取消',
    `product_name` VARCHAR(255) COMMENT '商品名称',
    `product_desc` TEXT COMMENT '商品描述',
    `notify_url` VARCHAR(512) COMMENT '通知回调URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `pay_time` DATETIME COMMENT '支付时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_contract_no` (`contract_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS `biz_transaction` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
    `transaction_no` VARCHAR(64) NOT NULL COMMENT '交易流水号',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
    `transaction_type` VARCHAR(32) NOT NULL COMMENT '交易类型: PAYMENT-支付, REFUND-退款',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '交易金额',
    `currency` VARCHAR(16) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    `transaction_status` VARCHAR(32) NOT NULL DEFAULT 'PROCESSING' COMMENT '交易状态: PROCESSING-处理中, SUCCESS-成功, FAILED-失败',
    `channel` VARCHAR(64) NOT NULL COMMENT '支付渠道: UNIONPAY-银联',
    `channel_transaction_no` VARCHAR(128) COMMENT '渠道交易号',
    `channel_response` TEXT COMMENT '渠道响应信息',
    `client_ip` VARCHAR(64) COMMENT '客户端IP',
    `risk_score` INT COMMENT '风险评分',
    `risk_level` VARCHAR(32) COMMENT '风险等级: LOW-低, MEDIUM-中, HIGH-高',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `complete_time` DATETIME COMMENT '完成时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_transaction_no` (`transaction_no`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_transaction_type` (`transaction_type`),
    INDEX `idx_transaction_status` (`transaction_status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易记录表';

CREATE TABLE IF NOT EXISTS `biz_refund` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '退款ID',
    `refund_no` VARCHAR(64) NOT NULL COMMENT '退款单号',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `original_transaction_no` VARCHAR(64) NOT NULL COMMENT '原交易流水号',
    `amount` DECIMAL(18,2) NOT NULL COMMENT '退款金额',
    `currency` VARCHAR(16) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PROCESSING' COMMENT '退款状态: PROCESSING-处理中, SUCCESS-成功, FAILED-失败',
    `channel` VARCHAR(64) NOT NULL COMMENT '退款渠道: UNIONPAY-银联',
    `channel_refund_no` VARCHAR(128) COMMENT '渠道退款单号',
    `channel_response` TEXT COMMENT '渠道响应信息',
    `reason` VARCHAR(512) COMMENT '退款原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `complete_time` DATETIME COMMENT '完成时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_refund_no` (`refund_no`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_original_transaction_no` (`original_transaction_no`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款表';

CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` VARCHAR(64) COMMENT '操作用户ID',
    `username` VARCHAR(64) COMMENT '操作用户名',
    `operation_type` VARCHAR(64) NOT NULL COMMENT '操作类型',
    `operation_module` VARCHAR(64) NOT NULL COMMENT '操作模块',
    `operation_desc` VARCHAR(512) COMMENT '操作描述',
    `request_method` VARCHAR(16) COMMENT '请求方法',
    `request_uri` VARCHAR(512) COMMENT '请求URI',
    `request_params` TEXT COMMENT '请求参数',
    `response_data` TEXT COMMENT '响应数据',
    `client_ip` VARCHAR(64) COMMENT '客户端IP',
    `user_agent` VARCHAR(512) COMMENT '用户代理',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '操作状态: 0-失败, 1-成功',
    `error_message` TEXT COMMENT '错误信息',
    `execution_time` BIGINT COMMENT '执行时间(毫秒)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_operation_module` (`operation_module`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS `sys_notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `notification_no` VARCHAR(64) NOT NULL COMMENT '通知编号',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `transaction_no` VARCHAR(64) COMMENT '交易流水号',
    `notification_type` VARCHAR(32) NOT NULL COMMENT '通知类型: PAYMENT-支付通知, REFUND-退款通知',
    `notification_url` VARCHAR(512) NOT NULL COMMENT '通知URL',
    `notification_data` TEXT COMMENT '通知数据',
    `status` VARCHAR(32) NOT NULL DEFAULT 'PENDING' COMMENT '通知状态: PENDING-待通知, SUCCESS-成功, FAILED-失败',
    `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    `max_retry_count` INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',
    `next_retry_time` DATETIME COMMENT '下次重试时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `complete_time` DATETIME COMMENT '完成时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_notification_no` (`notification_no`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_next_retry_time` (`next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知记录表';

INSERT INTO `sys_role` (`role_code`, `role_name`, `description`) VALUES 
('ADMIN', '系统管理员', '系统最高权限'),
('MERCHANT', '商户', '商户权限'),
('USER', '普通用户', '普通用户权限');

INSERT INTO `sys_user` (`user_id`, `username`, `password`, `real_name`, `status`) VALUES 
('admin001', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '系统管理员', 1);

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES 
(1, 1);