package com.singer.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 歌手VO
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
public class SingerVO {
    
    private Long id;
    
    private String name;
    
    private String avatar;
    
    private String photo;
    
    private String genre;
    
    private String country;
    
    private String description;
    
    private LocalDate birthDate;
    
    private Integer viewCount;
    
    private Integer favoriteCount;
    
    private BigDecimal avgRating;
    
    private String neteaseUrl;
    
    private String neteaseId;
    
    private String albums;
    
    private String songs;
    
    private LocalDateTime createTime;
    
    /**
     * 是否已收藏（需要登录）
     */
    private Boolean isFavorited;
    
    /**
     * 是否已评价（需要登录）
     */
    private Boolean hasReviewed;
    
}

