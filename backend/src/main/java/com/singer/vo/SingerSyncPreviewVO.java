package com.singer.vo;

import lombok.Data;

@Data
public class SingerSyncPreviewVO {

    private String source;

    private String sourceId;

    private String name;

    private String avatar;

    private String photo;

    private String genre;

    private String country;

    private String description;

    private String albums;

    private String songs;

    private Boolean duplicate;

    private Long existingSingerId;

    private String existingSingerName;
}
