package com.singer.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.singer.dto.SingerDTO;
import com.singer.vo.SingerVO;

/**
 * 歌手Service接口
 *
 * @author Singer System
 * @date 2025-01-04
 */
public interface SingerService {
    
    /**
     * 分页查询歌手列表
     *
     * @param page 页码
     * @param size 每页大小
     * @param keyword 搜索关键词
     * @param genre 流派
     * @param sortBy 排序字段
     * @return 分页结果
     */
    IPage<SingerVO> listSingers(Integer page, Integer size, String keyword, String genre, String sortBy);

    /**
     * 随机歌手列表
     */
    java.util.List<SingerVO> listRandomSingers(Integer limit);
    
    /**
     * 获取歌手详情
     *
     * @param singerId 歌手ID
     * @param userId 当前用户ID（可能为null）
     * @return 歌手详情
     */
    SingerVO getSingerDetail(Long singerId, Long userId);
    
    /**
     * 添加歌手（管理员）
     *
     * @param singerDTO 歌手信息
     */
    void addSinger(SingerDTO singerDTO);
    
    /**
     * 更新歌手（管理员）
     *
     * @param singerId 歌手ID
     * @param singerDTO 歌手信息
     */
    void updateSinger(Long singerId, SingerDTO singerDTO);
    
    /**
     * 删除歌手（管理员）
     *
     * @param singerId 歌手ID
     */
    void deleteSinger(Long singerId);
    
}

