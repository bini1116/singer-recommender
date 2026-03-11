package com.singer.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminRecommendRunLogVO {

    private Long id;

    private Long adminUserId;

    private Long targetUserId;

    private String algorithmType;

    private Integer limitCount;

    private Integer candidateCount;

    private Integer resultCount;

    private String status;

    private String message;

    private Long durationMs;

    private LocalDateTime createdTime;
}
