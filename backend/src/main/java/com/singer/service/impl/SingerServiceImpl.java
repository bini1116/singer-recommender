package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.singer.dto.SingerDTO;
import com.singer.entity.Favorite;
import com.singer.entity.Review;
import com.singer.entity.Singer;
import com.singer.exception.BusinessException;
import com.singer.mapper.FavoriteMapper;
import com.singer.mapper.ReviewMapper;
import com.singer.mapper.SingerMapper;
import com.singer.service.SingerService;
import com.singer.vo.SingerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 歌手Service实现类
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Service
public class SingerServiceImpl implements SingerService {
    
    @Autowired
    private SingerMapper singerMapper;
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Override
    public IPage<SingerVO> listSingers(Integer page, Integer size, String keyword, String genre, String sortBy) {
        // 构建查询条件
        LambdaQueryWrapper<Singer> queryWrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（歌手名称）
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Singer::getName, keyword);
        }
        
        // 流派筛选
        if (StrUtil.isNotBlank(genre)) {
            queryWrapper.eq(Singer::getGenre, genre);
        }
        
        // 排序
        if ("favorite".equals(sortBy)) {
            queryWrapper.orderByDesc(Singer::getFavoriteCount);
        } else if ("view".equals(sortBy)) {
            queryWrapper.orderByDesc(Singer::getViewCount);
        } else if ("time".equals(sortBy)) {
            queryWrapper.orderByDesc(Singer::getCreateTime);
        } else {
            // 默认按评分排序
            queryWrapper.orderByDesc(Singer::getAvgRating);
        }
        
        // 分页查询
        Page<Singer> pageParam = new Page<>(page, size);
        IPage<Singer> singerPage = singerMapper.selectPage(pageParam, queryWrapper);
        
        // 转换为VO
        return singerPage.convert(singer -> BeanUtil.copyProperties(singer, SingerVO.class));
    }

    @Override
    public java.util.List<SingerVO> listRandomSingers(Integer limit) {
        int size = limit == null || limit <= 0 ? 10 : limit;
        java.util.List<Singer> singers = singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .last("ORDER BY RAND() LIMIT " + size)
        );
        return singers.stream()
                .map(singer -> BeanUtil.copyProperties(singer, SingerVO.class))
                .collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    public SingerVO getSingerDetail(Long singerId, Long userId) {
        // 查询歌手
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            throw new BusinessException(404, "歌手不存在");
        }
        
        // 增加浏览量
        singerMapper.incrementViewCount(singerId);
        
        // 转换为VO
        SingerVO singerVO = BeanUtil.copyProperties(singer, SingerVO.class);
        
        // 如果用户已登录，查询收藏和评价状态
        if (userId != null) {
            // 查询是否已收藏
            Long favoriteCount = favoriteMapper.selectCount(
                    new LambdaQueryWrapper<Favorite>()
                            .eq(Favorite::getUserId, userId)
                            .eq(Favorite::getSingerId, singerId)
            );
            singerVO.setIsFavorited(favoriteCount > 0);
            
            // 查询是否已评价
            Long reviewCount = reviewMapper.selectCount(
                    new LambdaQueryWrapper<Review>()
                            .eq(Review::getUserId, userId)
                            .eq(Review::getSingerId, singerId)
            );
            singerVO.setHasReviewed(reviewCount > 0);
        } else {
            singerVO.setIsFavorited(false);
            singerVO.setHasReviewed(false);
        }
        
        return singerVO;
    }
    
    @Override
    public void addSinger(SingerDTO singerDTO) {
        Singer singer = BeanUtil.copyProperties(singerDTO, Singer.class);
        singer.setStatus(1);
        singer.setViewCount(0);
        singer.setFavoriteCount(0);
        singerMapper.insert(singer);
    }
    
    @Override
    public void updateSinger(Long singerId, SingerDTO singerDTO) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            throw new BusinessException(404, "歌手不存在");
        }
        
        BeanUtil.copyProperties(singerDTO, singer);
        singerMapper.updateById(singer);
    }
    
    @Override
    public void deleteSinger(Long singerId) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            throw new BusinessException(404, "歌手不存在");
        }
        
        // 软删除
        singerMapper.deleteById(singerId);
    }
    
}

