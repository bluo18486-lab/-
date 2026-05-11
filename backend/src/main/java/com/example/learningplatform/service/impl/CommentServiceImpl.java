package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.Comment;
import com.example.learningplatform.mapper.CommentMapper;
import com.example.learningplatform.service.CommentService;
import com.example.learningplatform.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public Comment addComment(Long resourceId, Long userId, String content, Integer score, Long parentId) {
        Comment comment = new Comment();
        comment.setResourceId(resourceId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setScore(score);
        comment.setParentId(parentId);
        comment.setStatus("published");
        comment.setCreateTime(new Date());
        comment.setUpdateTime(new Date());
        
        commentMapper.insert(comment);
        return comment;
    }
    // 获取资源评论列表
    @Override
    public List<Comment> getCommentsByResourceId(Long resourceId, int page, int size) {
        return commentMapper.selectByResourceId(resourceId, (page - 1) * size, size);
    }
    
    // 获取资源评论列表（带用户信息）
    @Override
    public List<CommentVO> getCommentsWithUserByResourceId(Long resourceId, int page, int size) {
        return commentMapper.selectCommentsWithUserByResourceId(resourceId, (page - 1) * size, size);
    }
    
    // 获取评论的回复列表（带用户信息）
    @Override
    public List<CommentVO> getRepliesByParentId(Long parentId) {
        return commentMapper.selectRepliesByParentId(parentId);
    }

    @Override
    public Double getAverageScoreByResourceId(Long resourceId) {
        return commentMapper.selectAverageScoreByResourceId(resourceId);
    }

    @Override
    public Integer getCommentCountByResourceId(Long resourceId) {
        return commentMapper.selectCommentCountByResourceId(resourceId);
    }

    @Override
    public boolean deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return false;
        }
        if (!comment.getUserId().equals(userId)) {
            return false;
        }
        commentMapper.deleteById(commentId);
        return true;
    }

    @Override
    public Comment getCommentById(Long commentId) {
        return commentMapper.selectById(commentId);
    }
}