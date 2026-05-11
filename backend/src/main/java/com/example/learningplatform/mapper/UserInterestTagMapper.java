package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.UserInterestTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserInterestTagMapper extends BaseMapper<UserInterestTag> {

    @Select("SELECT tag_id FROM user_interest_tag WHERE user_id = #{userId}")
    List<Long> selectTagIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_interest_tag WHERE user_id = #{userId}")
    List<UserInterestTag> selectByUserId(@Param("userId") Long userId);

    @Select("DELETE FROM user_interest_tag WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
}