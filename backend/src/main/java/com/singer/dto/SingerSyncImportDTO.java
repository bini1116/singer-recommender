package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SingerSyncImportDTO {

    @NotBlank(message = "来源不能为空")
    private String source;

    @NotBlank(message = "来源ID不能为空")
    private String sourceId;

    private String artistName;

    /**
     * create / update
     */
    private String mode = "create";

    private Long existingSingerId;
}
