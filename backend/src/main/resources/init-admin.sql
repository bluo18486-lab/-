-- 初始化管理员用户
-- 密码使用BCrypt加密，原始密码为: admin123
INSERT INTO user (username, password, email, nickname, avatar, role, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', 'admin@example.com', '管理员', 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin', 'admin', 'active');
