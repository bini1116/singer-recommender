package com.singer.vo;

import lombok.Data;

@Data
public class RecommendConfigVO {

    private Double cfScore;

    private Double contentScore;

    private Double hybridCf;

    private Double hybridCb;

    private Double halfLifeDays;

    private Integer maxPerGenre;
}
