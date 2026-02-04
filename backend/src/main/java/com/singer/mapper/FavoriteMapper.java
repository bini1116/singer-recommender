package com.singer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.singer.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收藏Mapper
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}

