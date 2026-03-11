package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SingerSyncSearchDTO {

    @NotBlank(message = "搜索关键词不能为空")
    private String keyword;

    private Integer limit = 8;
}
