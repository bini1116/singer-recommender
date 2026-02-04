package com.singer.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 歌手实体类
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
@TableName("singer")
public class Singer {
    
    /**
     * 歌手ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 歌手名称
     */
    private String name;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 歌手图片
     */
    private String photo;
    
    /**
     * 流派
     */
    private String genre;
    
    /**
     * 国家/地区
     */
    private String country;
    
    /**
     * 简介
     */
    private String description;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 收藏数
     */
    private Integer favoriteCount;
    
    /**
     * 平均评分
     */
    private BigDecimal avgRating;
    
    /**
     * 状态：1正常 0删除
     */
    @TableLogic
    private Integer status;
    
    /**
     * 网易云音乐链接
     */
    private String neteaseUrl;
    
    /**
     * 网易云歌手ID
     */
    private String neteaseId;
    
    /**
     * 专辑信息（JSON）
     */
    private String albums;
    
    /**
     * 热门歌曲（JSON）
     */
    private String songs;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
}

