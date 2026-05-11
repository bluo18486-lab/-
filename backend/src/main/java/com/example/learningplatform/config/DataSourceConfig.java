package com.example.learningplatform.config;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataSourceConfig {

    @Autowired
    private DataSource dataSource;

    @PostConstruct
    public void initDatabase() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            try {
                ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM comment");
                List<String> columns = new ArrayList<>();
                while (rs.next()) {
                    columns.add(rs.getString("Field"));
                }
                rs.close();

                boolean hasParentId = columns.contains("parent_id");
                System.out.println("comment 表的列: " + columns);
                System.out.println("parent_id 列存在: " + hasParentId);

                if (!hasParentId) {
                    System.out.println("添加 parent_id 列到 comment 表...");
                    stmt.execute("ALTER TABLE comment ADD COLUMN parent_id BIGINT DEFAULT 0");
                    System.out.println("parent_id 列添加成功!");
                }
            } catch (Exception e) {
                System.out.println("检查/修改 comment 表结构失败: " + e.getMessage());
            }

            try {
                stmt.execute("CREATE TABLE IF NOT EXISTS comment_like (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "comment_id BIGINT NOT NULL," +
                    "user_id BIGINT NOT NULL," +
                    "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (comment_id) REFERENCES comment(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE," +
                    "UNIQUE KEY uk_comment_user (comment_id, user_id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                System.out.println("comment_like 表检查完成");
            } catch (Exception e) {
                System.out.println("comment_like 表已存在或创建失败: " + e.getMessage());
            }

            System.out.println("Database structure check completed!");
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
