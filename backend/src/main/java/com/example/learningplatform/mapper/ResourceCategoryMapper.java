package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.ResourceCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ResourceCategoryMapper extends BaseMapper<ResourceCategory> {
    
    @Select("SELECT * FROM resource_category WHERE parent_id = #{parentId} ORDER BY sort ASC")
    List<ResourceCategory> selectByParentId(@Param("parentId") Long parentId);
    
    @Select("SELECT * FROM resource_category ORDER BY sort ASC")
    List<ResourceCategory> selectAllCategories();
    
    @Select("SELECT * FROM resource_category WHERE name = #{name}")
    ResourceCategory selectByName(@Param("name") String name);
}
