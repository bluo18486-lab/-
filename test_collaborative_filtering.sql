-- 清空现有测试数据
DELETE FROM user_behavior WHERE user_id > 1;

-- 用户2：偏好数学类资源
INSERT INTO user_behavior (user_id, resource_id, behavior_type, create_time) VALUES
(2, 413, 'view', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 414, 'view', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(2, 415, 'view', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(2, 422, 'view', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(2, 413, 'download', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(2, 414, 'collect', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 用户3：偏好语文类资源
INSERT INTO user_behavior (user_id, resource_id, behavior_type, create_time) VALUES
(3, 430, 'view', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(3, 431, 'view', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(3, 432, 'view', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(3, 433, 'view', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(3, 430, 'download', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 431, 'collect', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 用户4：偏好英语类资源
INSERT INTO user_behavior (user_id, resource_id, behavior_type, create_time) VALUES
(4, 434, 'view', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(4, 435, 'view', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(4, 436, 'view', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(4, 437, 'view', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, 434, 'download', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(4, 435, 'collect', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 用户5：偏好物理类资源
INSERT INTO user_behavior (user_id, resource_id, behavior_type, create_time) VALUES
(5, 417, 'view', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, 418, 'view', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(5, 419, 'view', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(5, 420, 'view', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(5, 417, 'download', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(5, 418, 'collect', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- 测试用户（user_id=1）：也偏好数学类资源（与用户2相似）
INSERT INTO user_behavior (user_id, resource_id, behavior_type, create_time) VALUES
(1, 413, 'view', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 414, 'view', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(1, 422, 'view', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 437, 'view', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 413, 'download', DATE_SUB(NOW(), INTERVAL 1 DAY));

SELECT '测试数据插入成功！' AS status;
SELECT COUNT(*) AS total_behaviors FROM user_behavior;
