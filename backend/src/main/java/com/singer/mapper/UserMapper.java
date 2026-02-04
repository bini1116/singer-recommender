package com.singer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.singer.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}

