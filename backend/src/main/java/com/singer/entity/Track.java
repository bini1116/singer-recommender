package com.singer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 歌曲实体类
 */
@Data
@TableName("track")
public class Track {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String trackName;
    private String artistName;
    private String genre;
    private Integer popularity;
    private Integer durationMs;
    private String coverUrl;
    
    // 音频特征
    private Float tempo;
    private Float energy;
    private Float danceability;
    private Float valence;
    private Float acousticness;
    private Float instrumentalness;
    private Float liveness;
    private Float speechiness;
    private Float loudness;
    private Integer trackKey;
    private Integer mode;
    private Integer timeSignature;
    
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
