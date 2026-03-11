package com.singer.controller;

import com.singer.common.Result;
import com.singer.dto.UpdatePasswordDTO;
import com.singer.dto.UpdateUserProfileDTO;
import com.singer.service.UserService;
import com.singer.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 用户资料Controller
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody @Valid UpdateUserProfileDTO profileDTO,
                                        HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("更新成功", userService.updateProfile(userId, profileDTO));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody @Valid UpdatePasswordDTO passwordDTO,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, passwordDTO);
        return Result.success("密码修改成功", null);
    }
}
