package com.singer.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏VO
 */
@Data
public class FavoriteVO {
    
    private Long id;
    
    private Long userId;
    
    private Long singerId;
    
    private String singerName;
    
    private String singerPhoto;
    
    private String singerGenre;
    
    private Double singerAvgRating;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

