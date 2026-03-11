package com.singer.vo;

import lombok.Data;

@Data
public class SingerBatchImportMessageVO {

    private Integer rowNumber;

    private String singerName;

    private String action;

    private String message;
}
