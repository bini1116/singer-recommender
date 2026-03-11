package com.singer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.common.Result;
import com.singer.dto.UserPreferenceDTO;
import com.singer.entity.Favorite;
import com.singer.mapper.FavoriteMapper;
import com.singer.mapper.SingerMapper;
import com.singer.service.FavoriteService;
import com.singer.vo.UserPreferenceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户偏好状态Controller
 */
@RestController
@RequestMapping("/api/user/preferences")
public class UserPreferenceController {
    
    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private SingerMapper singerMapper;
    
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

    /**
     * 获取用户偏好详情（与收藏保持一致）。
     */
    @GetMapping
    public Result<UserPreferenceVO> getPreferences(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(buildPreference(userId));
    }

    /**
     * 新增偏好（追加收藏）。
     */
    @PostMapping
    public Result<UserPreferenceVO> savePreferences(@RequestBody UserPreferenceDTO preferenceDTO,
                                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        syncPreferences(userId, preferenceDTO, false);
        return Result.success("保存成功", buildPreference(userId));
    }

    /**
     * 更新偏好（覆盖收藏集合）。
     */
    @PutMapping
    public Result<UserPreferenceVO> updatePreferences(@RequestBody UserPreferenceDTO preferenceDTO,
                                                      HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        syncPreferences(userId, preferenceDTO, true);
        return Result.success("更新成功", buildPreference(userId));
    }

    private UserPreferenceVO buildPreference(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime)
        );

        List<Long> singerIds = favorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toList());

        List<String> genres = singerIds.isEmpty()
                ? Collections.emptyList()
                : singerMapper.selectBatchIds(singerIds).stream()
                .map(singer -> singer.getGenre())
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        UserPreferenceVO vo = new UserPreferenceVO();
        vo.setSingerIds(singerIds);
        vo.setGenres(genres);
        vo.setLikedCount(singerIds.size());
        return vo;
    }

    private void syncPreferences(Long userId, UserPreferenceDTO preferenceDTO, boolean replace) {
        List<Long> targetSingerIds = preferenceDTO == null || preferenceDTO.getSingerIds() == null
                ? Collections.emptyList()
                : preferenceDTO.getSingerIds().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        List<Favorite> currentFavorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
        );
        Set<Long> currentSingerIds = currentFavorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());

        for (Long singerId : targetSingerIds) {
            if (!currentSingerIds.contains(singerId)) {
                favoriteService.addFavorite(userId, singerId);
            }
        }

        if (replace) {
            for (Favorite favorite : currentFavorites) {
                if (!targetSingerIds.contains(favorite.getSingerId())) {
                    favoriteService.removeFavorite(userId, favorite.getSingerId());
                }
            }
        }
    }
}
