-- 测试脚本：验证用户兴趣标签推荐功能

-- 1. 创建用户兴趣标签表（如果尚未创建）
CREATE TABLE IF NOT EXISTS user_interest_tag (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES resource_tag(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_tag (user_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 查询现有的标签（确认Java和Vue的tag_id）
SELECT * FROM resource_tag;

-- 3. 手动插入测试数据（新用户选择Java和Vue作为兴趣标签）
-- 假设Java的tag_id=1，Vue的tag_id=4
-- INSERT INTO user_interest_tag (user_id, tag_id) VALUES 
-- (2, 1),  -- 用户ID为2的用户选择了Java
-- (2, 4);  -- 用户ID为2的用户选择了Vue

-- 4. 查询用户的兴趣标签
-- SELECT * FROM user_interest_tag WHERE user_id = 2;

-- 5. 查询与Java标签相关的资源
-- SELECT r.* FROM resource r
-- JOIN resource_tag_relation rtr ON r.id = rtr.resource_id
-- WHERE rtr.tag_id = 1;

-- 6. 查询与Vue标签相关的资源
-- SELECT r.* FROM resource r
-- JOIN resource_tag_relation rtr ON r.id = rtr.resource_id
-- WHERE rtr.tag_id = 4;