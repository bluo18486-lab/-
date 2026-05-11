package com.example.learningplatform.service;

public interface CommentLikeService {
    boolean addLike(Long commentId, Long userId);
    boolean removeLike(Long commentId, Long userId);
    boolean isLiked(Long commentId, Long userId);
    Integer getLikeCount(Long commentId);
}