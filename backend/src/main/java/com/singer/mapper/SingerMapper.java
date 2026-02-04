package com.singer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.singer.entity.Singer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 歌手Mapper
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Mapper
public interface SingerMapper extends BaseMapper<Singer> {
    
    /**
     * 增加浏览量
     *
     * @param singerId 歌手ID
     */
    @Update("UPDATE singer SET view_count = view_count + 1 WHERE id = #{singerId}")
    void incrementViewCount(@Param("singerId") Long singerId);
    
}

