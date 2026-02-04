package com.singer.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价VO
 */
@Data
public class ReviewVO {
    
    private Long id;
    
    private Long userId;
    
    private String username;
    
    private String userAvatar;
    
    private Long singerId;
    
    private String singerName;
    
    private Integer rating;
    
    private String content;
    
    private Integer status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

