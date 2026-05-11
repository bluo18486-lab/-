package com.example.learningplatform.service;

import com.example.learningplatform.entity.Favorite;
import java.util.List;

public interface FavoriteService {
    boolean addFavorite(Long resourceId, Long userId);
    boolean removeFavorite(Long resourceId, Long userId);
    boolean isFavorite(Long resourceId, Long userId);
    List<Favorite> getFavoritesByUserId(Long userId, int page, int size);
    Integer getFavoriteCountByResourceId(Long resourceId);
}