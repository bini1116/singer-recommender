package com.singer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.common.Result;
import com.singer.entity.Favorite;
import com.singer.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户偏好状态Controller
 */
@RestController
@RequestMapping("/api/user/preferences")
public class UserPreferenceController {
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    /**
     * 是否已完成偏好建立（基于收藏）
     */
    @GetMapping("/status")
    public Result<Boolean> hasPreferences(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.success(false);
        }
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
        );
        return Result.success(count != null && count > 0);
    }
}
