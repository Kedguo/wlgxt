-- 创建权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(50) NOT NULL COMMENT '权限名称',
  `permission_code` varchar(50) NOT NULL COMMENT '权限编码',
  `url` varchar(200) DEFAULT NULL COMMENT '请求URL',
  `method` varchar(10) DEFAULT NULL COMMENT '请求方法',
  `description` varchar(200) DEFAULT NULL COMMENT '权限描述',
  `status` tinyint(4) DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 创建角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `permission_id` bigint(20) NOT NULL COMMENT '权限ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `idx_permission_id` (`permission_id`),
  CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 创建菜单表
CREATE TABLE IF NOT EXISTS `sys_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父菜单ID（0表示根菜单）',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(100) DEFAULT NULL COMMENT '菜单路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `permission_code` varchar(50) DEFAULT NULL COMMENT '所需权限编码',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序号',
  `type` tinyint(4) DEFAULT 1 COMMENT '菜单类型（1：目录，2：菜单，3：按钮）',
  `visible` tinyint(4) DEFAULT 1 COMMENT '是否可见（0：不可见，1：可见）',
  `status` tinyint(4) DEFAULT 1 COMMENT '状态（0：禁用，1：启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 更新用户表，添加角色ID字段（如果不存在）
ALTER TABLE `sys_user` ADD COLUMN IF NOT EXISTS `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID';
ALTER TABLE `sys_user` ADD CONSTRAINT IF NOT EXISTS `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`);
