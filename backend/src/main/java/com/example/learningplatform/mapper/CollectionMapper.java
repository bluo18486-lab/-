package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.UserCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollectionMapper extends BaseMapper<UserCollection> {
    List<Long> selectResourceIdsByUserId(@Param("userId") Long userId, @Param("page") int page, @Param("size") int size);
    UserCollection selectByUserIdAndResourceId(@Param("userId") Long userId, @Param("resourceId") Long resourceId);
    void deleteByUserIdAndResourceId(@Param("userId") Long userId, @Param("resourceId") Long resourceId);
}
