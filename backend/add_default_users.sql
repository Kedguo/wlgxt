-- 创建默认管理员账号和其他用户账号
-- 密码均为：123456

INSERT INTO sys_user (username, password, role_id, status, create_time, update_time) VALUES 
('admin', '$2a$10$1OYdnOqD187Xg2p8rZtH.OzLJ3Cx003bXcHj06MfLgE1JwX8T0b7e', 1, 1, NOW(), NOW()),
('finance', '$2a$10$1OYdnOqD187Xg2p8rZtH.OzLJ3Cx003bXcHj06MfLgE1JwX8T0b7e', 2, 1, NOW(), NOW()),
('hr', '$2a$10$1OYdnOqD187Xg2p8rZtH.OzLJ3Cx003bXcHj06MfLgE1JwX8T0b7e', 3, 1, NOW(), NOW());