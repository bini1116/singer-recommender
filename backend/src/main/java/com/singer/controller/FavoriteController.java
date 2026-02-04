package com.singer.controller;

import com.singer.common.Result;
import com.singer.service.FavoriteService;
import com.singer.vo.FavoriteVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 收藏Controller
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    /**
     * 添加收藏
     */
    @PostMapping("/{singerId}")
    public Result<FavoriteVO> addFavorite(@PathVariable Long singerId,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        FavoriteVO favorite = favoriteService.addFavorite(userId, singerId);
        return Result.success("收藏成功", favorite);
    }
    
    /**
     * 取消收藏
     */
    @DeleteMapping("/{singerId}")
    public Result<String> removeFavorite(@PathVariable Long singerId,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.removeFavorite(userId, singerId);
        return Result.success("取消收藏成功");
    }
    
    /**
     * 获取用户的收藏列表
     */
    @GetMapping("/my")
    public Result<List<FavoriteVO>> getMyFavorites(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FavoriteVO> favorites = favoriteService.getUserFavorites(userId);
        return Result.success(favorites);
    }
    
    /**
     * 检查是否已收藏某歌手
     */
    @GetMapping("/check/{singerId}")
    public Result<Boolean> isFavorited(@PathVariable Long singerId,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean isFavorited = favoriteService.isFavorited(userId, singerId);
        return Result.success(isFavorited);
    }
    
    /**
     * 获取歌手的收藏数
     */
    @GetMapping("/count/{singerId}")
    public Result<Long> getFavoriteCount(@PathVariable Long singerId) {
        Long count = favoriteService.getFavoriteCount(singerId);
        return Result.success(count);
    }
}

