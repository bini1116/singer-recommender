package com.singer.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SingerBatchImportResultVO {

    private String fileName;

    private String mode;

    private Integer totalRows = 0;

    private Integer importedCount = 0;

    private Integer updatedCount = 0;

    private Integer skippedCount = 0;

    private Integer failedCount = 0;

    private List<SingerBatchImportMessageVO> details = new ArrayList<>();
}
