package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户行为Mapper接口
 */
@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehavior> {
    
    /**
     * 根据用户ID查询行为记录
     */
    @Select("SELECT * FROM user_behavior WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<UserBehavior> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据资源ID查询行为记录
     */
    @Select("SELECT * FROM user_behavior WHERE resource_id = #{resourceId} ORDER BY create_time DESC")
    List<UserBehavior> selectByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 根据用户ID和行为类型查询记录
     */
    @Select("SELECT * FROM user_behavior WHERE user_id = #{userId} AND behavior_type = #{behaviorType} ORDER BY create_time DESC")
    List<UserBehavior> selectByUserIdAndType(@Param("userId") Long userId, @Param("behaviorType") String behaviorType);
}