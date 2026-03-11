package com.singer.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Size;

/**
 * 更新用户资料DTO
 */
@Data
public class UpdateUserProfileDTO {

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100位")
    private String email;

    @Size(max = 255, message = "头像地址长度不能超过255位")
    private String avatar;
}
