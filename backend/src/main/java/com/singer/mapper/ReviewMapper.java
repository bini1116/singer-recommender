package com.singer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.singer.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 评价Mapper
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    
    /**
     * 计算歌手平均评分
     *
     * @param singerId 歌手ID
     * @return 平均评分
     */
    @Select("SELECT AVG(rating) FROM review WHERE singer_id = #{singerId} AND status = 1")
    BigDecimal selectAvgRating(@Param("singerId") Long singerId);
    
}

