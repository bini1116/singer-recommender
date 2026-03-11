package com.singer.service;

import com.singer.dto.LoginDTO;
import com.singer.dto.RegisterDTO;
import com.singer.dto.UpdatePasswordDTO;
import com.singer.dto.UpdateUserProfileDTO;
import com.singer.vo.LoginVO;
import com.singer.common.PageInfo;
import com.singer.vo.AdminStatsVO;
import com.singer.vo.UserVO;

/**
 * 用户Service接口
 *
 * @author Singer System
 * @date 2025-01-04
 */
public interface UserService {
    
    /**
     * 用户注册
     *
     * @param registerDTO 注册信息
     * @return 用户信息
     */
    UserVO register(RegisterDTO registerDTO);
    
    /**
     * 用户登录
     *
     * @param loginDTO 登录信息
     * @return 登录响应（Token + 用户信息）
     */
    LoginVO login(LoginDTO loginDTO);
    
    /**
     * 根据ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long userId);

    /**
     * 刷新Token
     */
    LoginVO refreshToken(String token);

    /**
     * 更新当前用户资料
     */
    UserVO updateProfile(Long userId, UpdateUserProfileDTO profileDTO);

    /**
     * 更新当前用户密码
     */
    void updatePassword(Long userId, UpdatePasswordDTO passwordDTO);

    /**
     * 分页查询用户
     */
    PageInfo<UserVO> getUsers(Integer page, Integer size, String keyword);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long adminUserId, Long targetUserId, Integer status);

    /**
     * 获取管理后台统计
     */
    AdminStatsVO getAdminStatistics();
    
}

