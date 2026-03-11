package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.entity.Favorite;
import com.singer.entity.Singer;
import com.singer.exception.BusinessException;
import com.singer.mapper.FavoriteMapper;
import com.singer.mapper.SingerMapper;
import com.singer.service.FavoriteService;
import com.singer.vo.FavoriteVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏Service实现类
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Autowired
    private SingerMapper singerMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteVO addFavorite(Long userId, Long singerId) {
        // 检查歌手是否存在
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            throw new BusinessException(404, "歌手不存在");
        }
        
        // 检查是否已收藏
        Favorite existFavorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getSingerId, singerId)
        );
        if (existFavorite != null) {
            throw new BusinessException(400, "已经收藏过该歌手");
        }
        
        // 创建收藏
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setSingerId(singerId);
        
        favoriteMapper.insert(favorite);
        
        // 更新歌手收藏数
        updateFavoriteCount(singerId);
        
        // 返回收藏信息
        return getFavoriteVO(favorite);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long userId, Long singerId) {
        Favorite favorite = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getSingerId, singerId)
        );
        
        if (favorite == null) {
            throw new BusinessException(404, "收藏不存在");
        }
        
        favoriteMapper.deleteById(favorite.getId());
        
        // 更新歌手收藏数
        updateFavoriteCount(singerId);
    }
    
    @Override
    public List<FavoriteVO> getUserFavorites(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime)
        );
        
        return favorites.stream()
                .map(this::getFavoriteVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean isFavorited(Long userId, Long singerId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getSingerId, singerId)
        );
        return count > 0;
    }
    
    @Override
    public Long getFavoriteCount(Long singerId) {
        return favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getSingerId, singerId)
        );
    }
    
    /**
     * 转换为VO
     */
    private FavoriteVO getFavoriteVO(Favorite favorite) {
        FavoriteVO vo = BeanUtil.copyProperties(favorite, FavoriteVO.class);
        
        // 获取歌手信息
        Singer singer = singerMapper.selectById(favorite.getSingerId());
        if (singer != null) {
            vo.setSingerName(singer.getName());
            vo.setSingerPhoto(singer.getPhoto() != null ? singer.getPhoto() : singer.getAvatar());
            vo.setSingerGenre(singer.getGenre());
            vo.setSingerAvgRating(singer.getAvgRating() != null ? singer.getAvgRating().doubleValue() : 0.0);
        }
        
        return vo;
    }
    
    /**
     * 更新歌手收藏数
     */
    private void updateFavoriteCount(Long singerId) {
        Long count = getFavoriteCount(singerId);
        Singer singer = singerMapper.selectById(singerId);
        if (singer != null) {
            singer.setFavoriteCount(count.intValue());
            singerMapper.updateById(singer);
        }
    }
}
