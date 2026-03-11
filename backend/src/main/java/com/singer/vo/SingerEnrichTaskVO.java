package com.singer.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SingerEnrichTaskVO {

    private String taskId;

    private String status;

    private String message;

    private Integer limit;

    private Integer totalRows = 0;

    private Integer processedRows = 0;

    private String currentSingerName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private SingerBatchImportResultVO result;
}
