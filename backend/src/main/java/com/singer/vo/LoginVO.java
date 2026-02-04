package com.singer.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应VO
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {
    
    /**
     * Token
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserVO user;
    
}

