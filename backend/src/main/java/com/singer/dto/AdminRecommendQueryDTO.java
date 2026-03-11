package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AdminRecommendQueryDTO {

    @NotNull(message = "目标用户不能为空")
    private Long userId;

    @NotBlank(message = "算法类型不能为空")
    private String algorithmType;

    private Integer limit = 10;
}
