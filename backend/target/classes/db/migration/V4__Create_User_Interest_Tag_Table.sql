-- 用户兴趣标签表
CREATE TABLE IF NOT EXISTS user_interest_tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES resource_tag(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_tag (user_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 为已注册用户插入示例兴趣标签数据（测试用）
-- 假设用户ID为2，标签ID 1为Java，标签ID 4为Vue
-- INSERT INTO user_interest_tag (user_id, tag_id) VALUES (2, 1), (2, 4);