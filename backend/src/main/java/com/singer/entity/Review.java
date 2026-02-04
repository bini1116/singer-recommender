package com.singer.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价实体类
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
@TableName("review")
public class Review {
    
    /**
     * 评价ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField(insertStrategy = FieldStrategy.NOT_NULL)
    private Long userId;
    
    /**
     * 歌手ID
     */
    private Long singerId;
    
    /**
     * 评分（1-5）
     */
    private Integer rating;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 状态：0待审核 1已通过 2已拒绝
     */
    private Integer status;
    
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

