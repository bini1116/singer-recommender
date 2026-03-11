package com.singer.dto;

import lombok.Data;

@Data
public class RecommendConfigUpdateDTO {

    private Double cfScore;

    private Double contentScore;

    private Double hybridCf;

    private Double hybridCb;

    private Double halfLifeDays;

    private Integer maxPerGenre;
}
