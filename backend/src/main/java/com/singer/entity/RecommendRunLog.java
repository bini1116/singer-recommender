package com.singer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("recommend_run_log")
public class RecommendRunLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long adminUserId;

    private Long targetUserId;

    private String algorithmType;

    private Integer limitCount;

    private Integer candidateCount;

    private Integer resultCount;

    @TableField("status")
    private String runStatus;

    private String message;

    private Long durationMs;

    @TableField(fill = com.baomidou.mybatisplus.annotation.FieldFill.INSERT)
    private LocalDateTime createdTime;
}
