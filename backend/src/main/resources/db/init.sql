-- 风控标准表
CREATE TABLE `risk_control_standard` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `standard_name` varchar(100) NOT NULL COMMENT '标准名称',
  `industry` varchar(50) DEFAULT NULL COMMENT '适用行业',
  `description` text COMMENT '标准描述',
  `is_default` tinyint DEFAULT '0' COMMENT '是否默认标准（1-是，0-否）',
  `is_enabled` tinyint DEFAULT '1' COMMENT '是否启用（1-启用，0-禁用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_industry` (`industry`),
  KEY `idx_is_default` (`is_default`),
  KEY `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风控标准表';

-- 评分规则表
CREATE TABLE `risk_score_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `standard_id` bigint NOT NULL COMMENT '所属标准ID',
  `rule_name` varchar(100) NOT NULL COMMENT '规则名称',
  `rule_type` varchar(50) NOT NULL COMMENT '规则类型（basicInfo、businessInfo、judicialInfo等）',
  `rule_description` text COMMENT '规则描述',
  `weight` decimal(5,2) DEFAULT '1.00' COMMENT '权重',
  `score_range_min` int DEFAULT '0' COMMENT '评分范围最小值',
  `score_range_max` int DEFAULT '100' COMMENT '评分范围最大值',
  `is_enabled` tinyint DEFAULT '1' COMMENT '是否启用（1-启用，0-禁用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_standard_id` (`standard_id`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_is_enabled` (`is_enabled`),
  CONSTRAINT `fk_rule_standard` FOREIGN KEY (`standard_id`) REFERENCES `risk_control_standard` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风控评分规则表';

-- 风控评估记录表
CREATE TABLE `risk_evaluation_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `enterprise_id` bigint NOT NULL COMMENT '企业ID',
  `total_score` int DEFAULT '0' COMMENT '总分',
  `evaluation_result` tinyint DEFAULT '0' COMMENT '评估结果（1-通过，2-拒绝，3-需人工审核）',
  `evaluation_status` tinyint DEFAULT '1' COMMENT '评估状态（1-待评估，2-评估中，3-评估完成，4-评估失败）',
  `ai_evaluation_report` text COMMENT 'AI评估报告',
  `review_result` tinyint DEFAULT '0' COMMENT '审核结果（1-通过，2-拒绝）',
  `review_comments` text COMMENT '审核意见',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_enterprise_id` (`enterprise_id`),
  KEY `idx_evaluation_result` (`evaluation_result`),
  KEY `idx_evaluation_status` (`evaluation_status`),
  KEY `idx_review_result` (`review_result`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风控评估记录表';

-- 风控评估明细表
CREATE TABLE `risk_evaluation_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `evaluation_id` bigint NOT NULL COMMENT '评估记录ID',
  `rule_id` bigint DEFAULT NULL COMMENT '评分规则ID',
  `rule_type` varchar(50) DEFAULT NULL COMMENT '规则类型',
  `rule_name` varchar(100) DEFAULT NULL COMMENT '规则名称',
  `score` int DEFAULT '0' COMMENT '评分',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_evaluation_id` (`evaluation_id`),
  KEY `idx_rule_id` (`rule_id`),
  KEY `idx_rule_type` (`rule_type`),
  CONSTRAINT `fk_detail_evaluation` FOREIGN KEY (`evaluation_id`) REFERENCES `risk_evaluation_record` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_detail_rule` FOREIGN KEY (`rule_id`) REFERENCES `risk_score_rule` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风控评估明细表';

-- 数据接口配置表
CREATE TABLE `data_interface_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `interface_name` varchar(100) NOT NULL COMMENT '接口名称',
  `interface_type` varchar(50) NOT NULL COMMENT '接口类型（business-工商信息，judicial-司法信息等）',
  `api_url` varchar(255) NOT NULL COMMENT 'API地址',
  `api_key` varchar(255) DEFAULT NULL COMMENT 'API密钥',
  `request_method` varchar(10) DEFAULT 'GET' COMMENT '请求方式（GET、POST）',
  `request_params` text COMMENT '请求参数（JSON格式）',
  `is_enabled` tinyint DEFAULT '1' COMMENT '是否启用（1-启用，0-禁用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_interface_type` (`interface_type`),
  KEY `idx_is_enabled` (`is_enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据接口配置表';

-- 插入默认风控标准
INSERT INTO `risk_control_standard` (`standard_name`, `industry`, `description`, `is_default`, `is_enabled`) VALUES 
('通用风控标准', '通用', '适用于所有行业的通用风控标准', 1, 1),
('金融行业风控标准', '金融', '适用于金融行业的风控标准', 0, 1),
('制造业风控标准', '制造业', '适用于制造业的风控标准', 0, 1),
('互联网行业风控标准', '互联网', '适用于互联网行业的风控标准', 0, 1);

-- 插入默认评分规则
INSERT INTO `risk_score_rule` (`standard_id`, `rule_name`, `rule_type`, `rule_description`, `weight`, `score_range_min`, `score_range_max`) VALUES 
(1, '基本信息完整性', 'basicInfo', '企业基本信息的完整性和准确性', 1.00, 0, 40),
(1, '工商信息评估', 'businessInfo', '企业工商信息的真实性和合法性', 1.00, 0, 50),
(1, '司法信息评估', 'judicialInfo', '企业司法记录和信用状况', 1.00, 0, 30),
(1, '舆情信息评估', 'publicOpinion', '企业舆情信息和社会声誉', 1.00, 0, 20),
(1, '财务信息评估', 'financialInfo', '企业财务状况和经营能力', 1.00, 0, 30),
(1, '上下游关系评估', 'upstreamDownstream', '企业上下游供应链的稳定性', 1.00, 0, 30);

-- 插入默认数据接口配置（模拟数据）
INSERT INTO `data_interface_config` (`interface_name`, `interface_type`, `api_url`, `api_key`, `request_method`, `is_enabled`) VALUES 
('工商信息查询接口', 'business', 'https://api.example.com/business/info', 'test_key_123', 'GET', 1),
('司法信息查询接口', 'judicial', 'https://api.example.com/judicial/info', 'test_key_456', 'GET', 1),
('舆情监测接口', 'publicOpinion', 'https://api.example.com/public/opinion', 'test_key_789', 'POST', 1),
('财务信息接口', 'financial', 'https://api.example.com/financial/info', 'test_key_abc', 'POST', 1),
('上下游关系查询接口', 'upstreamDownstream', 'https://api.example.com/upstream/downstream', 'test_key_def', 'GET', 1);
