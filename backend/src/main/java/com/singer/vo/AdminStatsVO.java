package com.singer.vo;

import lombok.Data;

/**
 * 管理后台统计VO
 */
@Data
public class AdminStatsVO {

    private Long totalUsers;

    private Long totalSingers;

    private Long totalReviews;

    private Long totalFavorites;

    private Long todayNewUsers;

    private Long todayNewReviews;
}
