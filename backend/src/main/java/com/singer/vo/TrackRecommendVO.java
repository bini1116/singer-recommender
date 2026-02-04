package com.singer.vo;

import lombok.Data;

@Data
public class TrackRecommendVO {
    private Long id;
    private String trackName;
    private String artistName;
    private String genre;
    private String coverUrl;
    private Integer popularity;
    
    // 关键特征（用于前端雷达图展示）
    private Float energy;
    private Float danceability;
    private Float valence;
    private Float acousticness;
    private String recommendReason;
    
    // 相似度得分
    private Double score;
}
