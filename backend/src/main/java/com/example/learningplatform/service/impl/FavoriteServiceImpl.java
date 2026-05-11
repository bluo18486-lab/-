package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.Favorite;
import com.example.learningplatform.mapper.FavoriteMapper;
import com.example.learningplatform.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public boolean addFavorite(Long resourceId, Long userId) {
        // 先检查是否已收藏
        Favorite existing = favoriteMapper.selectByResourceIdAndUserId(resourceId, userId);
        if (existing != null) {
            return true; // 已收藏
        }
        
        Favorite favorite = new Favorite();
        favorite.setResourceId(resourceId);
        favorite.setUserId(userId);
        favorite.setCreateTime(new Date());
        
        return favoriteMapper.insert(favorite) > 0;
    }

    @Override
    public boolean removeFavorite(Long resourceId, Long userId) {
        Favorite favorite = favoriteMapper.selectByResourceIdAndUserId(resourceId, userId);
        if (favorite == null) {
            return true; // 未收藏，无需删除
        }
        
        return favoriteMapper.deleteById(favorite.getId()) > 0;
    }

    @Override
    public boolean isFavorite(Long resourceId, Long userId) {
        Favorite favorite = favoriteMapper.selectByResourceIdAndUserId(resourceId, userId);
        return favorite != null;
    }

    @Override
    public List<Favorite> getFavoritesByUserId(Long userId, int page, int size) {
        return favoriteMapper.selectByUserId(userId, (page - 1) * size, size);
    }

    @Override
    public Integer getFavoriteCountByResourceId(Long resourceId) {
        return favoriteMapper.selectCountByResourceId(resourceId);
    }
}