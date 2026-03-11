package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class AdminBatchUserStatusDTO {

    @NotEmpty(message = "用户列表不能为空")
    private List<Long> userIds;

    @NotNull(message = "状态不能为空")
    private Integer status;
}
