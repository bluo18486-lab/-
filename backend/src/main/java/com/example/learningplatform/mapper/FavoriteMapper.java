package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    Favorite selectByResourceIdAndUserId(@Param("resourceId") Long resourceId, @Param("userId") Long userId);
    List<Favorite> selectByUserId(@Param("userId") Long userId, @Param("page") int page, @Param("size") int size);
    Integer selectCountByResourceId(@Param("resourceId") Long resourceId);
    
    @Select("SELECT c.id, c.resource_id, c.user_id, c.create_time, " +
            "r.id AS res_id, r.title, r.description, r.cover_url, r.file_type, " +
            "r.download_count, r.view_count, r.score " +
            "FROM collection c " +
            "INNER JOIN resource r ON c.resource_id = r.id " +
            "WHERE c.user_id = #{userId} AND r.status = 'active' " +
            "ORDER BY c.create_time DESC LIMIT #{offset}, #{size}")
    List<java.util.Map<String, Object>> selectFavoritesWithResourceByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);
    
    @Select("SELECT COUNT(*) FROM collection c " +
            "INNER JOIN resource r ON c.resource_id = r.id " +
            "WHERE c.user_id = #{userId} AND r.status = 'active'")
    int countFavoritesWithResourceByUserId(@Param("userId") Long userId);
}