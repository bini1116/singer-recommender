package com.singer.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户偏好DTO
 */
@Data
public class UserPreferenceDTO {

    private List<Long> singerIds;
}
