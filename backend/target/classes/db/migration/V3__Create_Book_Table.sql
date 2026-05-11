-- 创建图书表
CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(500) NOT NULL COMMENT '图书标题',
    `author` VARCHAR(200) DEFAULT NULL COMMENT '作者',
    `isbn` VARCHAR(50) DEFAULT NULL COMMENT 'ISBN编号',
    `publish_year` INT DEFAULT NULL COMMENT '出版年份',
    `publisher` VARCHAR(200) DEFAULT NULL COMMENT '出版社',
    `cover_url` VARCHAR(1000) DEFAULT NULL COMMENT '封面图片URL',
    `description` TEXT COMMENT '图书简介',
    `subjects` TEXT COMMENT '主题标签，JSON格式',
    `open_library_key` VARCHAR(100) DEFAULT NULL COMMENT 'Open Library唯一标识',
    `language` VARCHAR(50) DEFAULT NULL COMMENT '语言',
    `page_count` INT DEFAULT NULL COMMENT '页数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建者ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_title` (`title`),
    KEY `idx_author` (`author`),
    KEY `idx_isbn` (`isbn`),
    KEY `idx_open_library_key` (`open_library_key`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 添加唯一索引，防止重复导入同一本图书
ALTER TABLE `book` ADD UNIQUE KEY `uk_title_author` (`title`, `author`);
