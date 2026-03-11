package com.singer.vo;

import lombok.Data;

import java.util.List;

@Data
public class SingerSyncCandidateVO {

    private String source;

    private String sourceId;

    private String name;

    private String country;

    private String genre;

    private String avatar;

    private String description;

    private List<String> aliases;
}
