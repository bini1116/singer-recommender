package com.singer.controller;

import com.singer.common.Result;
import com.singer.service.RecommendService;
import com.singer.vo.RecommendSingerVO;
import com.singer.vo.SingerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 推荐Controller
 */
@RestController
@RequestMapping("/api/recommend")
public class RecommendController {
    
    @Autowired
    private RecommendService recommendService;
    
    /**
     * 获取热门推荐
     */
    @GetMapping("/hot")
    public Result<List<SingerVO>> getHotRecommend(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<SingerVO> singers = recommendService.getHotRecommend(limit);
        return Result.success(singers);
    }
    
    /**
     * 获取个性化推荐（需要登录）
     */
    @GetMapping("/personalized")
    public Result<List<SingerVO>> getPersonalizedRecommend(
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<SingerVO> singers = recommendService.getPersonalizedRecommend(userId, limit);
        return Result.success(singers);
    }
    
    /**
     * 获取相似歌手推荐
     */
    @GetMapping("/similar/{singerId}")
    public Result<List<SingerVO>> getSimilarSingers(
            @PathVariable Long singerId,
            @RequestParam(defaultValue = "6") Integer limit) {
        List<SingerVO> singers = recommendService.getSimilarSingers(singerId, limit);
        return Result.success(singers);
    }
    
    /**
     * 协同过滤推荐（User-Based Collaborative Filtering）
     * 基于相似用户的推荐
     */
    @GetMapping("/collaborative")
    public Result<List<RecommendSingerVO>> getCollaborativeFilteringRecommend(
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<RecommendSingerVO> singers = recommendService.getCollaborativeFilteringRecommend(userId, limit);
        return Result.success(singers);
    }
    
    /**
     * 基于内容的推荐（Content-Based Filtering）
     * 基于歌手特征相似度的推荐
     */
    @GetMapping("/content")
    public Result<List<RecommendSingerVO>> getContentBasedRecommend(
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<RecommendSingerVO> singers = recommendService.getContentBasedRecommend(userId, limit);
        return Result.success(singers);
    }
    
    /**
     * 混合推荐算法（Hybrid Recommendation）
     * 综合协同过滤和基于内容的推荐
     */
    @GetMapping("/hybrid")
    public Result<List<RecommendSingerVO>> getHybridRecommend(
            @RequestParam(defaultValue = "12") Integer limit,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<RecommendSingerVO> singers = recommendService.getHybridRecommend(userId, limit);
        return Result.success(singers);
    }
}

