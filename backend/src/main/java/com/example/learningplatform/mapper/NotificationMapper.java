package com.example.learningplatform.mapper;

import com.example.learningplatform.entity.Notification;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("INSERT INTO notification (user_id, type, title, content, resource_id, status, create_time) " +
            "VALUES (#{userId}, #{type}, #{title}, #{content}, #{resourceId}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("SELECT * FROM notification WHERE user_id = #{userId} AND status = 0 ORDER BY create_time DESC")
    List<Notification> selectUnreadByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND status = 0")
    int countUnreadByUserId(@Param("userId") Long userId);

    @Update("UPDATE notification SET status = 1 WHERE id = #{id}")
    int markAsRead(@Param("id") Long id);

    @Update("UPDATE notification SET status = 1 WHERE user_id = #{userId}")
    int markAllAsRead(@Param("userId") Long userId);

    @Delete("DELETE FROM notification WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Delete("DELETE FROM notification WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM notification WHERE resource_id = #{resourceId}")
    int deleteByResourceId(@Param("resourceId") String resourceId);
}