package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.CollectionFolderRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollectionFolderRelationMapper extends BaseMapper<CollectionFolderRelation> {
    List<Long> selectResourceIdsByFolderId(@Param("folderId") Long folderId, @Param("page") int page, @Param("size") int size);
    void deleteByFolderIdAndResourceId(@Param("folderId") Long folderId, @Param("resourceId") Long resourceId);
}