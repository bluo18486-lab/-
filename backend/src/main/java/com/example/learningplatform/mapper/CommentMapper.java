package com.example.learningplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningplatform.entity.Comment;
import com.example.learningplatform.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    List<Comment> selectByResourceId(@Param("resourceId") Long resourceId, @Param("page") int page, @Param("size") int size);
    List<CommentVO> selectCommentsWithUserByResourceId(@Param("resourceId") Long resourceId, @Param("page") int page, @Param("size") int size);
    List<CommentVO> selectRepliesByParentId(@Param("parentId") Long parentId);
    List<Comment> selectByUserId(@Param("userId") Long userId, @Param("page") int page, @Param("size") int size);
    Double selectAverageScoreByResourceId(@Param("resourceId") Long resourceId);
    Integer selectCommentCountByResourceId(@Param("resourceId") Long resourceId);
}