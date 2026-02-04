package com.singer.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户VO
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
public class UserVO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 角色
     */
    private String role;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
}

