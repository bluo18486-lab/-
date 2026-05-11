package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {
    
    @Select("SELECT * FROM resource WHERE status = 'active' ORDER BY view_count DESC LIMIT #{limit}")
    List<Resource> selectHotResources(@Param("limit") int limit);
    
    @Select("SELECT * FROM resource WHERE category_id = #{categoryId} AND status = 'active' ORDER BY create_time DESC LIMIT #{page}, #{size}")
    List<Resource> selectResourcesByCategory(@Param("categoryId") Long categoryId, @Param("page") int page, @Param("size") int size);
    
    @Select("SELECT r.* FROM resource r INNER JOIN resource_tag_relation rtr ON r.id = rtr.resource_id WHERE rtr.tag_id = #{tagId} AND r.status = 'active' ORDER BY r.create_time DESC LIMIT #{page}, #{size}")
    List<Resource> selectResourcesByTag(@Param("tagId") Long tagId, @Param("page") int page, @Param("size") int size);

    @Select("SELECT COUNT(r.id) FROM resource r INNER JOIN resource_tag_relation rtr ON r.id = rtr.resource_id WHERE rtr.tag_id = #{tagId} AND r.status = 'active'")
    int countResourcesByTag(@Param("tagId") Long tagId);

    @Select("SELECT * FROM resource WHERE (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) AND status = 'active' ORDER BY create_time DESC LIMIT #{page}, #{size}")
    List<Resource> searchResources(@Param("keyword") String keyword, @Param("page") int page, @Param("size") int size);
    
    @Select("<script>" +
            "SELECT * FROM resource WHERE status = 'active' " +
            "<if test='categoryId != null'>AND category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'>AND (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "ORDER BY create_time DESC LIMIT #{page}, #{size}" +
            "</script>")
    List<Resource> selectResourcesByCondition(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, @Param("page") int page, @Param("size") int size);
    
    @Select("SELECT * FROM resource WHERE status = 'active' ORDER BY create_time DESC LIMIT #{page}, #{size}")
    List<Resource> selectAllResources(@Param("page") int page, @Param("size") int size);
    
    @Select("SELECT COUNT(*) FROM resource WHERE status = 'active'")
    int countAllResources();
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM resource WHERE status = 'active' " +
            "<if test='categoryId != null'>AND category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'>AND (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "</script>")
    int countResourcesByCondition(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);
    
    @Select("SELECT r.*, c.name AS category_name FROM resource r LEFT JOIN resource_category c ON r.category_id = c.id WHERE r.user_id = #{userId} ORDER BY r.create_time DESC LIMIT #{page}, #{size}")
    List<Resource> selectByUserId(@Param("userId") Long userId, @Param("page") int page, @Param("size") int size);
    
    @Select("SELECT COUNT(*) FROM resource WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);
    
    @Update("UPDATE resource SET view_count = view_count + 1 WHERE id = #{id}")
    void updateViewCount(@Param("id") Long id);
    
    @Update("UPDATE resource SET download_count = download_count + 1 WHERE id = #{id}")
    void updateDownloadCount(@Param("id") Long id);
    
    @Update("UPDATE resource SET score = #{score} WHERE id = #{id}")
    void updateScore(@Param("id") Long id, @Param("score") Double score);
    
    // 管理员审核相关方法
    @Select("SELECT * FROM resource WHERE status = #{status} ORDER BY create_time DESC LIMIT #{page}, #{size}")
    List<Resource> selectByStatus(@Param("status") String status, @Param("page") int page, @Param("size") int size);
    
    @Select("SELECT COUNT(*) FROM resource WHERE status = #{status}")
    int countByStatus(@Param("status") String status);
    
    @Select("<script>" +
            "SELECT * FROM resource " +
            "<where>" +
            "<if test='status != null and status != \"\"'>status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "<if test='status != null and status != \"\"'> AND </if>" +
            "(title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Resource> selectAllResourcesWithStatus(@Param("status") String status, @Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);
    
    @Select("<script>" +
            "SELECT COUNT(*) FROM resource " +
            "<where>" +
            "<if test='status != null and status != \"\"'>status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "<if test='status != null and status != \"\"'> AND </if>" +
            "(title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            "</where>" +
            "</script>")
    int countAllResourcesWithStatus(@Param("status") String status, @Param("keyword") String keyword);
    
    // 仪表盘统计方法
    @Select("SELECT COALESCE(SUM(download_count), 0) FROM resource")
    int sumDownloadCount();
    
    @Select("SELECT DATE(create_time) AS date, COUNT(*) AS count FROM resource WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) GROUP BY DATE(create_time) ORDER BY date DESC")
    List<java.util.Map<String, Object>> selectUploadTrend(@Param("days") int days);
    
    // 检查分类下是否有资源
    @Select("SELECT COUNT(*) FROM resource WHERE category_id = #{categoryId}")
    int countByCategoryId(@Param("categoryId") Long categoryId);
    
    // 按分类ID查询资源（用于推荐）
    @Select("SELECT r.*, c.name AS category_name FROM resource r LEFT JOIN resource_category c ON r.category_id = c.id WHERE r.category_id = #{categoryId} AND r.status = 'active' ORDER BY r.view_count DESC LIMIT 20")
    List<Resource> selectByCategoryId(@Param("categoryId") Long categoryId);
}
