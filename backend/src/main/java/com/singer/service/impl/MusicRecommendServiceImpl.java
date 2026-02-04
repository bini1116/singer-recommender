package com.singer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.singer.entity.Track;
import com.singer.mapper.TrackMapper;
import com.singer.service.MusicRecommendService;
import com.singer.vo.TrackRecommendVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MusicRecommendServiceImpl extends ServiceImpl<TrackMapper, Track> implements MusicRecommendService {

    @Override
    public List<TrackRecommendVO> recommendByAudioFeatures(Long trackId, Integer limit) {
        // 1. 获取目标歌曲
        Track target = this.getById(trackId);
        if (target == null) {
            return Collections.emptyList();
        }
        
        // 2. 获取候选集 (为了性能，先限制同流派或随机采样)
        // 这里简单起见，取同流派的 Top 1000 热门歌曲作为候选
        List<Track> candidates = this.list(new LambdaQueryWrapper<Track>()
                .eq(Track::getGenre, target.getGenre())
                .ne(Track::getId, target.getId()) // 排除自己
                .orderByDesc(Track::getPopularity)
                .last("LIMIT 1000"));
                
        // 如果同流派太少，补充一些全库热门
        if (candidates.size() < 100) {
            List<Track> globalHot = this.list(new LambdaQueryWrapper<Track>()
                .ne(Track::getId, target.getId())
                .orderByDesc(Track::getPopularity)
                .last("LIMIT 200"));
            candidates.addAll(globalHot);
        }
        
        // 3. 计算余弦相似度
        PriorityQueue<TrackRecommendVO> pq = new PriorityQueue<>(
                Comparator.comparingDouble(TrackRecommendVO::getScore)); // 小顶堆，保留最大的
                
        for (Track candidate : candidates) {
            double similarity = calculateCosineSimilarity(target, candidate);
            
            TrackRecommendVO vo = new TrackRecommendVO();
            BeanUtils.copyProperties(candidate, vo);
            vo.setScore(similarity);
            vo.setRecommendReason("听感相似度 " + String.format("%.0f%%", similarity * 100));
            
            pq.offer(vo);
            if (pq.size() > limit) {
                pq.poll();
            }
        }
        
        // 4. 转换结果
        List<TrackRecommendVO> result = new ArrayList<>(pq);
        result.sort((a, b) -> Double.compare(b.getScore(), a.getScore())); // 降序
        return result;
    }

    @Override
    public List<TrackRecommendVO> recommendByScenario(String scenario, Integer limit) {
        LambdaQueryWrapper<Track> wrapper = new LambdaQueryWrapper<>();
        String reason = "";
        
        switch (scenario.toLowerCase()) {
            case "workout": // 运动：高能量、高节奏
                wrapper.ge(Track::getEnergy, 0.7)
                       .ge(Track::getTempo, 120)
                       .orderByDesc(Track::getPopularity);
                reason = "适合运动的高能节拍";
                break;
            case "study": // 学习：低人声、低能量、高纯音乐度
                wrapper.le(Track::getEnergy, 0.4)
                       .le(Track::getSpeechiness, 0.3)
                       .ge(Track::getAcousticness, 0.5)
                       .orderByDesc(Track::getPopularity);
                reason = "适合专注的背景音乐";
                break;
            case "party": // 派对：高可舞性、高快乐度
                wrapper.ge(Track::getDanceability, 0.7)
                       .ge(Track::getValence, 0.6)
                       .orderByDesc(Track::getPopularity);
                reason = "派对必备的动感金曲";
                break;
            case "sleep": // 助眠：极低能量、低响度
                wrapper.le(Track::getEnergy, 0.3)
                       .le(Track::getLoudness, -10)
                       .orderByDesc(Track::getPopularity);
                reason = "舒缓助眠";
                break;
            default:
                return getRandomRecommendation(limit);
        }
        
        wrapper.last("LIMIT " + limit);
        List<Track> tracks = this.list(wrapper);
        
        String finalReason = reason;
        return tracks.stream().map(t -> {
            TrackRecommendVO vo = new TrackRecommendVO();
            BeanUtils.copyProperties(t, vo);
            vo.setRecommendReason(finalReason);
            vo.setScore(0.9); // 默认高分
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<TrackRecommendVO> getRandomRecommendation(Integer limit) {
        // 随机获取热门歌曲
        List<Track> tracks = this.list(new LambdaQueryWrapper<Track>()
                .orderByDesc(Track::getPopularity)
                .last("LIMIT 100")); // 取前100乱序
        
        Collections.shuffle(tracks);
        
        return tracks.stream()
                .limit(limit)
                .map(t -> {
                    TrackRecommendVO vo = new TrackRecommendVO();
                    BeanUtils.copyProperties(t, vo);
                    vo.setRecommendReason("热门推荐");
                    vo.setScore(0.8);
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 计算两首歌曲的余弦相似度
     * 基于: energy, danceability, valence, acousticness, instrumentalness
     */
    private double calculateCosineSimilarity(Track t1, Track t2) {
        // 特征向量
        double[] v1 = {
            t1.getEnergy(), t1.getDanceability(), t1.getValence(), 
            t1.getAcousticness(), t1.getInstrumentalness()
        };
        double[] v2 = {
            t2.getEnergy(), t2.getDanceability(), t2.getValence(), 
            t2.getAcousticness(), t2.getInstrumentalness()
        };
        
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < v1.length; i++) {
            dotProduct += v1[i] * v2[i];
            norm1 += v1[i] * v1[i];
            norm2 += v2[i] * v2[i];
        }
        
        if (norm1 == 0 || norm2 == 0) return 0.0;
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
