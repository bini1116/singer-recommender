package com.singer.service;

import com.singer.vo.FavoriteVO;

import java.util.List;

/**
 * 收藏Service
 */
public interface FavoriteService {
    
    /**
     * 添加收藏
     */
    FavoriteVO addFavorite(Long userId, Long singerId);
    
    /**
     * 取消收藏
     */
    void removeFavorite(Long userId, Long singerId);
    
    /**
     * 获取用户的收藏列表
     */
    List<FavoriteVO> getUserFavorites(Long userId);
    
    /**
     * 检查用户是否已收藏某歌手
     */
    boolean isFavorited(Long userId, Long singerId);
    
    /**
     * 获取收藏数量
     */
    Long getFavoriteCount(Long singerId);
}

