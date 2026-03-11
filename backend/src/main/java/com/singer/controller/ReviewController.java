package com.singer.controller;

import com.singer.common.PageInfo;
import com.singer.common.Result;
import com.singer.dto.ReviewDTO;
import com.singer.service.ReviewService;
import com.singer.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 评价Controller
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * 添加评价
     */
    @PostMapping
    public Result<ReviewVO> addReview(@RequestBody @Valid ReviewDTO reviewDTO,
                                      HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ReviewVO reviewVO = reviewService.addReview(userId, reviewDTO);
        return Result.success("评价成功", reviewVO);
    }

    /**
     * 更新评价
     */
    @PutMapping("/{id}")
    public Result<ReviewVO> updateReview(@PathVariable Long id,
                                         @RequestBody @Valid ReviewDTO reviewDTO,
                                         HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ReviewVO reviewVO = reviewService.updateReview(userId, id, reviewDTO);
        return Result.success("更新成功", reviewVO);
    }
    
    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteReview(@PathVariable Long id,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");
        reviewService.deleteReview(userId, role, id);
        return Result.success("删除成功");
    }
    
    /**
     * 获取歌手的评价列表（分页）
     */
    @GetMapping("/singer/{singerId}")
    public Result<PageInfo<ReviewVO>> getReviewsBySinger(
            @PathVariable Long singerId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageInfo<ReviewVO> pageInfo = reviewService.getReviewsBySinger(singerId, page, size);
        return Result.success(pageInfo);
    }
    
    /**
     * 获取当前用户的评价列表
     */
    @GetMapping("/my")
    public Result<List<ReviewVO>> getMyReviews(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ReviewVO> reviews = reviewService.getReviewsByUser(userId);
        return Result.success(reviews);
    }
    
    /**
     * 检查用户是否已评价某歌手
     */
    @GetMapping("/check/{singerId}")
    public Result<Boolean> hasReviewed(@PathVariable Long singerId,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean hasReviewed = reviewService.hasReviewed(userId, singerId);
        return Result.success(hasReviewed);
    }
    
    /**
     * 获取用户对某歌手的评价
     */
    @GetMapping("/singer/{singerId}/my")
    public Result<ReviewVO> getUserReview(@PathVariable Long singerId,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ReviewVO review = reviewService.getUserReview(userId, singerId);
        return Result.success(review);
    }
    
    /**
     * 更新评价状态（管理员）
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id,
                                     @RequestBody java.util.Map<String, Integer> params) {
        reviewService.updateReviewStatus(id, params.get("status"));
        return Result.success("状态更新成功");
    }
    
    /**
     * 获取所有评论（管理员）
     */
    @GetMapping("/admin/all")
    public Result<PageInfo<ReviewVO>> getAllReviews(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageInfo<ReviewVO> pageInfo = reviewService.getAllReviews(page, size);
        return Result.success(pageInfo);
    }
}
