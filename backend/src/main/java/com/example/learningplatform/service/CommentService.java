package com.example.learningplatform.service;

import com.example.learningplatform.entity.Comment;
import com.example.learningplatform.vo.CommentVO;
import java.util.List;

public interface CommentService {
    Comment addComment(Long resourceId, Long userId, String content, Integer score, Long parentId);
    List<Comment> getCommentsByResourceId(Long resourceId, int page, int size);
    List<CommentVO> getCommentsWithUserByResourceId(Long resourceId, int page, int size);
    List<CommentVO> getRepliesByParentId(Long parentId);
    Double getAverageScoreByResourceId(Long resourceId);
    Integer getCommentCountByResourceId(Long resourceId);
    boolean deleteComment(Long commentId, Long userId);
    Comment getCommentById(Long commentId);
}