package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.CommentLike;
import com.example.learningplatform.mapper.CommentLikeMapper;
import com.example.learningplatform.service.CommentLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class CommentLikeServiceImpl implements CommentLikeService {

    @Autowired
    private CommentLikeMapper commentLikeMapper;

    @Override
    public boolean addLike(Long commentId, Long userId) {
        // 先检查是否已点赞
        CommentLike existing = commentLikeMapper.selectByCommentIdAndUserId(commentId, userId);
        if (existing != null) {
            return true; // 已点赞
        }
        
        CommentLike like = new CommentLike();
        like.setCommentId(commentId);
        like.setUserId(userId);
        like.setCreateTime(new Date());
        
        return commentLikeMapper.insert(like) > 0;
    }

    @Override
    public boolean removeLike(Long commentId, Long userId) {
        CommentLike like = commentLikeMapper.selectByCommentIdAndUserId(commentId, userId);
        if (like == null) {
            return true; // 未点赞，无需删除
        }
        
        return commentLikeMapper.deleteById(like.getId()) > 0;
    }

    @Override
    public boolean isLiked(Long commentId, Long userId) {
        CommentLike like = commentLikeMapper.selectByCommentIdAndUserId(commentId, userId);
        return like != null;
    }

    @Override
    public Integer getLikeCount(Long commentId) {
        return commentLikeMapper.selectCountByCommentId(commentId);
    }
}