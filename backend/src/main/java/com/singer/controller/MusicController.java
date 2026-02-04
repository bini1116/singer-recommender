package com.singer.controller;

import com.singer.common.Result;
import com.singer.service.MusicRecommendService;
import com.singer.vo.TrackRecommendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/music")
public class MusicController {

    @Autowired
    private MusicRecommendService musicRecommendService;

    /**
     * 基于歌曲ID推荐相似歌曲
     */
    @GetMapping("/recommend/{trackId}")
    public Result<List<TrackRecommendVO>> recommendByTrack(@PathVariable Long trackId) {
        return Result.success(musicRecommendService.recommendByAudioFeatures(trackId, 10));
    }

    /**
     * 基于场景推荐
     */
    @GetMapping("/scenario/{type}")
    public Result<List<TrackRecommendVO>> recommendByScenario(@PathVariable String type) {
        return Result.success(musicRecommendService.recommendByScenario(type, 12));
    }
    
    /**
     * 随机/热门推荐 (用于首页)
     */
    @GetMapping("/random")
    public Result<List<TrackRecommendVO>> getRandom() {
        return Result.success(musicRecommendService.getRandomRecommendation(12));
    }
}
