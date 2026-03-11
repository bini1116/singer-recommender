package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.common.PageInfo;
import com.singer.dto.LoginDTO;
import com.singer.dto.RegisterDTO;
import com.singer.dto.UpdatePasswordDTO;
import com.singer.dto.UpdateUserProfileDTO;
import com.singer.entity.User;
import com.singer.exception.BusinessException;
import com.singer.mapper.FavoriteMapper;
import com.singer.mapper.ReviewMapper;
import com.singer.mapper.SingerMapper;
import com.singer.mapper.UserMapper;
import com.singer.service.UserService;
import com.singer.util.JwtUtil;
import com.singer.vo.AdminStatsVO;
import com.singer.vo.LoginVO;
import com.singer.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户Service实现类
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SingerMapper singerMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public UserVO register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsernameAnyStatus(registerDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (StrUtil.isNotBlank(registerDTO.getEmail())) {
            existUser = userMapper.selectByEmailAnyStatus(registerDTO.getEmail());
            if (existUser != null) {
                throw new BusinessException(400, "邮箱已被注册");
            }
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        user.setAvatar("/avatar/default.jpg");
        
        userMapper.insert(user);
        
        // 返回用户信息
        return BeanUtil.copyProperties(user, UserVO.class);
    }
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 查询用户
        User user = userMapper.selectByIdentityAnyStatus(loginDTO.getUsername());
        
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        // 返回登录信息
        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);
        return new LoginVO(token, userVO);
    }
    
    @Override
    public UserVO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public LoginVO refreshToken(String token) {
        String newToken = jwtUtil.refreshToken(token);
        if (newToken == null) {
            throw new BusinessException(401, "Token无效，无法续期");
        }

        Long userId = jwtUtil.getUserIdFromToken(newToken);
        User user = userMapper.selectByIdAnyStatus(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(403, "账号不可用，无法续期");
        }

        UserVO userVO = BeanUtil.copyProperties(user, UserVO.class);
        return new LoginVO(newToken, userVO);
    }

    @Override
    public UserVO updateProfile(Long userId, UpdateUserProfileDTO profileDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (StrUtil.isNotBlank(profileDTO.getEmail())) {
            User existUser = userMapper.selectByEmailAnyStatus(profileDTO.getEmail());
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new BusinessException(400, "邮箱已被占用");
            }
            user.setEmail(profileDTO.getEmail());
        }

        if (StrUtil.isNotBlank(profileDTO.getAvatar())) {
            user.setAvatar(profileDTO.getAvatar());
        }

        userMapper.updateById(user);
        return BeanUtil.copyProperties(userMapper.selectById(userId), UserVO.class);
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordDTO passwordDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (!passwordEncoder.matches(passwordDTO.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(400, "当前密码错误");
        }

        if (passwordEncoder.matches(passwordDTO.getNewPassword(), user.getPassword())) {
            throw new BusinessException(400, "新密码不能与当前密码相同");
        }

        user.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public PageInfo<UserVO> getUsers(Integer page, Integer size, String keyword) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safeSize = size == null || size < 1 ? 10 : size;
        long offset = (safePage - 1) * safeSize;

        List<UserVO> records = userMapper.listUsersAnyStatus(keyword, safeSize, offset).stream()
                .map(user -> BeanUtil.copyProperties(user, UserVO.class))
                .collect(Collectors.toList());
        Long totalCount = userMapper.countUsersAnyStatus(keyword);
        long total = totalCount == null ? 0 : totalCount;
        long pages = total == 0 ? 0 : (total + safeSize - 1) / safeSize;

        return new PageInfo<>(records, total, safeSize, safePage, pages);
    }

    @Override
    public void updateUserStatus(Long adminUserId, Long targetUserId, Integer status) {
        User targetUser = userMapper.selectByIdAnyStatus(targetUserId);
        if (targetUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if ("ADMIN".equals(targetUser.getRole()) && adminUserId.equals(targetUserId) && status == 0) {
            throw new BusinessException(400, "不能禁用当前管理员账号");
        }

        userMapper.updateStatusDirect(targetUserId, status);
    }

    @Override
    public AdminStatsVO getAdminStatistics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        AdminStatsVO stats = new AdminStatsVO();
        stats.setTotalUsers(userMapper.countAllUsers());
        stats.setTotalSingers(singerMapper.selectCount(new LambdaQueryWrapper<com.singer.entity.Singer>()));
        stats.setTotalReviews(reviewMapper.selectCount(new LambdaQueryWrapper<com.singer.entity.Review>()));
        stats.setTotalFavorites(favoriteMapper.selectCount(new LambdaQueryWrapper<com.singer.entity.Favorite>()));
        stats.setTodayNewUsers(userMapper.countUsersCreatedAfter(startOfDay));
        stats.setTodayNewReviews(reviewMapper.selectCount(
                new LambdaQueryWrapper<com.singer.entity.Review>()
                        .ge(com.singer.entity.Review::getCreateTime, startOfDay)
        ));
        return stats;
    }
    
}

