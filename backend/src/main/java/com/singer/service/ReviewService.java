package com.singer.service;

import com.singer.common.PageInfo;
import com.singer.dto.ReviewDTO;
import com.singer.vo.ReviewVO;

import java.util.List;

/**
 * 评价Service
 */
public interface ReviewService {
    
    /**
     * 添加评价（用户对歌手评分和评论）
     */
    ReviewVO addReview(Long userId, ReviewDTO reviewDTO);

    /**
     * 更新评价
     */
    ReviewVO updateReview(Long userId, Long reviewId, ReviewDTO reviewDTO);
    
    /**
     * 删除评价（用户只能删除自己的评价，管理员可以删除任何评价）
     */
    void deleteReview(Long userId, String role, Long reviewId);
    
    /**
     * 获取歌手的评价列表（分页）
     */
    PageInfo<ReviewVO> getReviewsBySinger(Long singerId, Integer page, Integer size);
    
    /**
     * 获取用户的评价列表
     */
    List<ReviewVO> getReviewsByUser(Long userId);
    
    /**
     * 检查用户是否已评价某歌手
     */
    boolean hasReviewed(Long userId, Long singerId);
    
    /**
     * 获取用户对某歌手的评价
     */
    ReviewVO getUserReview(Long userId, Long singerId);
    
    /**
     * 更新评价状态（管理员审核）
     */
    void updateReviewStatus(Long reviewId, Integer status);
    
    /**
     * 获取所有评论（管理员）
     */
    PageInfo<ReviewVO> getAllReviews(Integer page, Integer size);
}

