package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.ResourceTagRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 资源标签关系Mapper接口
 */
@Mapper
public interface ResourceTagRelationMapper extends BaseMapper<ResourceTagRelation> {
    
    /**
     * 根据资源ID查询标签ID列表
     */
    @Select("SELECT tag_id FROM resource_tag_relation WHERE resource_id = #{resourceId}")
    List<Long> selectTagIdsByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 根据标签ID查询资源ID列表
     */
    @Select("SELECT resource_id FROM resource_tag_relation WHERE tag_id = #{tagId}")
    List<Long> selectResourceIdsByTagId(@Param("tagId") Long tagId);
    
    /**
     * 根据资源ID删除所有标签关联
     */
    @Select("DELETE FROM resource_tag_relation WHERE resource_id = #{resourceId}")
    void deleteByResourceId(@Param("resourceId") Long resourceId);
    
    /**
     * 根据标签ID删除所有资源关联
     */
    @Select("DELETE FROM resource_tag_relation WHERE tag_id = #{tagId}")
    void deleteByTagId(@Param("tagId") Long tagId);
}