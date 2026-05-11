package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.ResourceTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ResourceTagMapper extends BaseMapper<ResourceTag> {
    
    @Select("SELECT t.*, COUNT(rtr.resource_id) as resource_count FROM resource_tag t LEFT JOIN resource_tag_relation rtr ON t.id = rtr.tag_id GROUP BY t.id ORDER BY resource_count DESC LIMIT #{limit}")
    List<ResourceTag> selectHotTags(@Param("limit") int limit);
    
    @Select("SELECT * FROM resource_tag WHERE name = #{name}")
    ResourceTag selectByName(@Param("name") String name);
    
    @Select("SELECT t.* FROM resource_tag t INNER JOIN resource_tag_relation rtr ON t.id = rtr.tag_id WHERE rtr.resource_id = #{resourceId}")
    List<ResourceTag> selectByResourceId(@Param("resourceId") Long resourceId);
}
