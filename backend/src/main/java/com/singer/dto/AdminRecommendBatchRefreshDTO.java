package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class AdminRecommendBatchRefreshDTO {

    @NotEmpty(message = "目标用户不能为空")
    private List<Long> userIds;

    @NotBlank(message = "算法类型不能为空")
    private String algorithmType;

    private Integer limit = 10;
}
