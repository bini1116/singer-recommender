package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.singer.common.PageInfo;
import com.singer.dto.ReviewDTO;
import com.singer.entity.Review;
import com.singer.entity.Singer;
import com.singer.entity.User;
import com.singer.exception.BusinessException;
import com.singer.mapper.ReviewMapper;
import com.singer.mapper.SingerMapper;
import com.singer.mapper.UserMapper;
import com.singer.service.ReviewService;
import com.singer.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价Service实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private SingerMapper singerMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO addReview(Long userId, ReviewDTO reviewDTO) {
        // 检查歌手是否存在
        Singer singer = singerMapper.selectById(reviewDTO.getSingerId());
        if (singer == null) {
            throw new BusinessException(404, "歌手不存在");
        }
        
        // 检查是否已评价
        Review existReview = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .eq(Review::getSingerId, reviewDTO.getSingerId())
        );
        if (existReview != null) {
            if (Integer.valueOf(2).equals(existReview.getStatus())) {
                existReview.setRating(reviewDTO.getRating());
                existReview.setContent(reviewDTO.getContent());
                existReview.setStatus(1);
                reviewMapper.updateById(existReview);
                updateSingerStats(reviewDTO.getSingerId());
                return getReviewVO(existReview);
            }
            throw new BusinessException(400, "您已经评价过该歌手，不能重复评价");
        }
        
        // 创建评价
        Review review = new Review();
        review.setUserId(userId);
        review.setSingerId(reviewDTO.getSingerId());
        review.setRating(reviewDTO.getRating());
        review.setContent(reviewDTO.getContent());
        review.setStatus(1); // 默认审核通过
        
        reviewMapper.insert(review);
        
        // 更新歌手的平均评分和浏览量
        updateSingerStats(reviewDTO.getSingerId());
        
        // 返回评价信息
        return getReviewVO(review);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO updateReview(Long userId, Long reviewId, ReviewDTO reviewDTO) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能修改自己的评价");
        }
        if (!review.getSingerId().equals(reviewDTO.getSingerId())) {
            throw new BusinessException(400, "评价关联的歌手不能修改");
        }

        review.setRating(reviewDTO.getRating());
        review.setContent(reviewDTO.getContent());
        review.setStatus(1);
        reviewMapper.updateById(review);
        updateSingerStats(review.getSingerId());
        return getReviewVO(reviewMapper.selectById(reviewId));
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long userId, String role, Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        
        // 管理员可以删除任何评价，普通用户只能删除自己的评价
        boolean isAdmin = "ADMIN".equals(role);
        boolean isOwner = review.getUserId().equals(userId);
        
        if (!isAdmin && !isOwner) {
            throw new BusinessException(403, "无权删除他人的评价");
        }
        
        Long singerId = review.getSingerId();
        reviewMapper.deleteById(reviewId);
        
        // 更新歌手统计信息
        updateSingerStats(singerId);
    }
    
    @Override
    public PageInfo<ReviewVO> getReviewsBySinger(Long singerId, Integer page, Integer size) {
        Page<Review> pageParam = new Page<>(page, size);
        Page<Review> result = reviewMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getSingerId, singerId)
                        .eq(Review::getStatus, 1) // 只显示审核通过的
                        .orderByDesc(Review::getCreateTime)
        );
        
        List<ReviewVO> voList = result.getRecords().stream()
                .map(this::getReviewVO)
                .collect(Collectors.toList());
        
        return new PageInfo<>(
                voList,
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }
    
    @Override
    public List<ReviewVO> getReviewsByUser(Long userId) {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .orderByDesc(Review::getCreateTime)
        );
        
        return reviews.stream()
                .map(this::getReviewVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean hasReviewed(Long userId, Long singerId) {
        Long count = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .eq(Review::getSingerId, singerId)
                        .ne(Review::getStatus, 2) // 排除已拒绝的
        );
        return count > 0;
    }
    
    @Override
    public ReviewVO getUserReview(Long userId, Long singerId) {
        Review review = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .eq(Review::getSingerId, singerId)
                        .ne(Review::getStatus, 2) // 排除已拒绝的
        );
        
        return review == null ? null : getReviewVO(review);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReviewStatus(Long reviewId, Integer status) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        
        review.setStatus(status);
        reviewMapper.updateById(review);
        
        // 更新歌手统计信息
        updateSingerStats(review.getSingerId());
    }
    
    /**
     * 转换为VO
     */
    private ReviewVO getReviewVO(Review review) {
        ReviewVO vo = BeanUtil.copyProperties(review, ReviewVO.class);
        
        // 获取用户信息
        User user = userMapper.selectById(review.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setUserAvatar(user.getAvatar());
        }
        
        // 获取歌手信息
        Singer singer = singerMapper.selectById(review.getSingerId());
        if (singer != null) {
            vo.setSingerName(singer.getName());
        }
        
        return vo;
    }
    
    @Override
    public PageInfo<ReviewVO> getAllReviews(Integer page, Integer size) {
        Page<Review> pageParam = new Page<>(page, size);
        IPage<Review> result = reviewMapper.selectPage(
                pageParam,
                new LambdaQueryWrapper<Review>()
                        .orderByDesc(Review::getCreateTime)
        );
        
        List<ReviewVO> voList = result.getRecords().stream()
                .map(this::getReviewVO)
                .collect(Collectors.toList());
        
        return new PageInfo<>(
                voList,
                result.getTotal(),
                result.getSize(),
                result.getCurrent(),
                result.getPages()
        );
    }
    
    /**
     * 更新歌手统计信息（平均评分、浏览量）
     */
    private void updateSingerStats(Long singerId) {
        // 计算平均评分
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getSingerId, singerId)
                        .eq(Review::getStatus, 1)
        );
        
        Singer singer = singerMapper.selectById(singerId);
        if (singer != null) {
            if (reviews.isEmpty()) {
                singer.setAvgRating(BigDecimal.ZERO);
            } else {
                double avgRating = reviews.stream()
                        .mapToInt(Review::getRating)
                        .average()
                        .orElse(0.0);
                singer.setAvgRating(BigDecimal.valueOf(Math.round(avgRating * 10) / 10.0));
            }
            singerMapper.updateById(singer);
        }
    }
}
