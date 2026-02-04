package com.singer.service;

import com.singer.vo.RecommendSingerVO;
import com.singer.vo.SingerVO;

import java.util.List;

/**
 * 推荐Service
 */
public interface RecommendService {
    
    /**
     * 获取热门推荐（基于收藏数和评分）
     */
    List<SingerVO> getHotRecommend(Integer limit);
    
    /**
     * 获取个性化推荐（基于用户收藏的流派）
     */
    List<SingerVO> getPersonalizedRecommend(Long userId, Integer limit);
    
    /**
     * 获取相似歌手推荐（基于流派）
     */
    List<SingerVO> getSimilarSingers(Long singerId, Integer limit);
    
    /**
     * 协同过滤推荐（User-Based Collaborative Filtering）
     * 基于用户相似度推荐
     */
    List<RecommendSingerVO> getCollaborativeFilteringRecommend(Long userId, Integer limit);
    
    /**
     * 基于内容的推荐（Content-Based Filtering）
     * 基于歌手特征相似度推荐
     */
    List<RecommendSingerVO> getContentBasedRecommend(Long userId, Integer limit);
    
    /**
     * 混合推荐算法（Hybrid Recommendation）
     * 综合协同过滤和基于内容的推荐
     */
    List<RecommendSingerVO> getHybridRecommend(Long userId, Integer limit);
}

