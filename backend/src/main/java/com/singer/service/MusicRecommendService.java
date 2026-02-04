package com.singer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.singer.entity.Track;
import com.singer.vo.TrackRecommendVO;

import java.util.List;

public interface MusicRecommendService extends IService<Track> {
    
    /**
     * 基于音频特征推荐相似歌曲
     * @param trackId 目标歌曲ID
     * @param limit 推荐数量
     * @return 推荐歌曲列表
     */
    List<TrackRecommendVO> recommendByAudioFeatures(Long trackId, Integer limit);
    
    /**
     * 根据场景推荐歌曲
     * @param scenario 场景（workout, study, party, sleep）
     * @param limit 推荐数量
     * @return 推荐歌曲列表
     */
    List<TrackRecommendVO> recommendByScenario(String scenario, Integer limit);
    
    /**
     * 获取随机推荐（冷启动）
     * @param limit 数量
     * @return 推荐歌曲列表
     */
    List<TrackRecommendVO> getRandomRecommendation(Integer limit);
}
