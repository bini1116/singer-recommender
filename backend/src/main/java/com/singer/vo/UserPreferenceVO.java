package com.singer.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户偏好VO
 */
@Data
public class UserPreferenceVO {

    private List<Long> singerIds;

    private List<String> genres;

    private Integer likedCount;
}
