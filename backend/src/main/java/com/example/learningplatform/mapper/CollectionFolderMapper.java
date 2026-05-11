package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.CollectionFolder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollectionFolderMapper extends BaseMapper<CollectionFolder> {
    List<CollectionFolder> selectByUserId(@Param("userId") Long userId);
}