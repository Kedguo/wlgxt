-- 企业信息表
CREATE TABLE `enterprise` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '企业ID',
  `enterprise_name` VARCHAR(255) NOT NULL COMMENT '企业名称',
  `unified_social_credit_code` VARCHAR(20) NOT NULL COMMENT '统一社会信用代码',
  `legal_person` VARCHAR(50) NOT NULL COMMENT '法人姓名',
  `legal_person_id_card` VARCHAR(20) NOT NULL COMMENT '法人身份证号',
  `business_license_url` VARCHAR(500) NOT NULL COMMENT '营业执照图片URL',
  `id_card_front_url` VARCHAR(500) NOT NULL COMMENT '法人身份证正面URL',
  `id_card_back_url` VARCHAR(500) NOT NULL COMMENT '法人身份证反面URL',
  `account_permit_url` VARCHAR(500) NOT NULL COMMENT '开户许可证URL',
  `bank_name` VARCHAR(100) NOT NULL COMMENT '银行名称',
  `bank_account` VARCHAR(30) NOT NULL COMMENT '银行账号',
  `contact_name` VARCHAR(50) NOT NULL COMMENT '联系人姓名',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系人电话',
  `contact_email` VARCHAR(100) NOT NULL COMMENT '联系人邮箱',
  `ai_recruitment_authorized` TINYINT NOT NULL DEFAULT 0 COMMENT 'AI招募匹配授权状态：0-未授权，1-已授权',
  `login_account` VARCHAR(100) NULL COMMENT '登录账号',
  `login_password` VARCHAR(255) NULL COMMENT '登录密码',
  `client_login_url` VARCHAR(500) NULL COMMENT '客户端登录链接',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-审核通过，2-审核拒绝',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_unified_social_credit_code` (`unified_social_credit_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- 灵工档案表
CREATE TABLE `freelancer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '灵工ID',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `id_card` VARCHAR(20) NOT NULL COMMENT '身份证号',
  `gender` TINYINT NOT NULL COMMENT '性别：0-女，1-男',
  `birthday` DATE NOT NULL COMMENT '出生日期',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `address` VARCHAR(500) NOT NULL COMMENT '地址',
  `bank_name` VARCHAR(100) NOT NULL COMMENT '银行名称',
  `bank_account` VARCHAR(30) NOT NULL COMMENT '银行账号',
  `id_card_front_url` VARCHAR(500) NOT NULL COMMENT '身份证正面URL',
  `id_card_back_url` VARCHAR(500) NOT NULL COMMENT '身份证反面URL',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='灵工档案表';

-- 任务表
CREATE TABLE `task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `enterprise_id` BIGINT NOT NULL COMMENT '发布企业ID',
  `task_name` VARCHAR(255) NOT NULL COMMENT '任务名称',
  `task_description` TEXT NOT NULL COMMENT '任务描述',
  `settlement_type` TINYINT NOT NULL COMMENT '结算类型：1-按日结算，2-按周结算，3-按月结算，4-按项目结算',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NULL COMMENT '结束时间',
  `acceptance_time` DATETIME NULL COMMENT '验收时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-已关闭，1-进行中',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_enterprise_id` (`enterprise_id`),
  CONSTRAINT `fk_task_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `enterprise` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 结算单表
CREATE TABLE `settlement_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '结算单ID',
  `enterprise_id` BIGINT NOT NULL COMMENT '企业ID',
  `task_id` BIGINT NOT NULL COMMENT '任务ID',
  `freelancer_id` BIGINT NOT NULL COMMENT '灵工ID',
  `settlement_period` VARCHAR(50) NOT NULL COMMENT '结算周期',
  `work_days` INT NOT NULL COMMENT '工作天数',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `tax_amount` DECIMAL(10,2) NOT NULL COMMENT '个税金额',
  `actual_pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实际支付金额',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-待结算，2-已结算，3-已支付',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_enterprise_id` (`enterprise_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_freelancer_id` (`freelancer_id`),
  CONSTRAINT `fk_settlement_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `enterprise` (`id`),
  CONSTRAINT `fk_settlement_task` FOREIGN KEY (`task_id`) REFERENCES `task` (`id`),
  CONSTRAINT `fk_settlement_freelancer` FOREIGN KEY (`freelancer_id`) REFERENCES `freelancer` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算单表';

-- 发票表
CREATE TABLE `invoice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '发票ID',
  `enterprise_id` BIGINT NOT NULL COMMENT '企业ID',
  `invoice_type` TINYINT NOT NULL COMMENT '发票类型：1-增值税专用发票，2-增值税普通发票',
  `invoice_code` VARCHAR(20) NOT NULL COMMENT '发票代码',
  `invoice_number` VARCHAR(20) NOT NULL COMMENT '发票号码',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '发票金额',
  `tax_rate` DECIMAL(4,2) NOT NULL COMMENT '税率',
  `tax_amount` DECIMAL(10,2) NOT NULL COMMENT '税额',
  `invoice_date` DATE NOT NULL COMMENT '开票日期',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已开票，2-已认证，3-已作废',
  `invoice_url` VARCHAR(500) NOT NULL COMMENT '发票图片URL',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_code_number` (`invoice_code`, `invoice_number`),
  KEY `idx_enterprise_id` (`enterprise_id`),
  CONSTRAINT `fk_invoice_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `enterprise` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- 资金流水表
CREATE TABLE `fund_flow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `enterprise_id` BIGINT NULL COMMENT '企业ID（可为空，如平台收入）',
  `freelancer_id` BIGINT NULL COMMENT '灵工ID（可为空，如企业充值）',
  `biz_type` TINYINT NOT NULL COMMENT '业务类型：1-企业充值，2-灵工提现，3-工资发放，4-平台服务费',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '金额',
  `balance` DECIMAL(10,2) NOT NULL COMMENT '余额',
  `trade_no` VARCHAR(100) NOT NULL COMMENT '交易单号',
  `remark` VARCHAR(500) NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_enterprise_id` (`enterprise_id`),
  KEY `idx_freelancer_id` (`freelancer_id`),
  KEY `idx_biz_type` (`biz_type`),
  CONSTRAINT `fk_fund_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `enterprise` (`id`),
  CONSTRAINT `fk_fund_freelancer` FOREIGN KEY (`freelancer_id`) REFERENCES `freelancer` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金流水表';

-- 用户表（权限管理）
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(255) NULL COMMENT '角色描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 初始化角色数据
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`) VALUES 
('管理员', 'ADMIN', '系统管理员，拥有所有权限'),
('财务', 'FINANCE', '财务人员，负责结算和资金管理'),
('HR', 'HR', '人力资源，负责任务发布和灵工管理');