package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.entity.Favorite;
import com.singer.entity.Review;
import com.singer.entity.Singer;
import com.singer.config.RecommendProperties;
import com.singer.mapper.FavoriteMapper;
import com.singer.mapper.ReviewMapper;
import com.singer.mapper.SingerMapper;
import com.singer.service.RecommendService;
import com.singer.util.RecommendAlgorithm;
import com.singer.vo.RecommendSingerVO;
import com.singer.vo.SingerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐Service实现
 */
@Service
public class RecommendServiceImpl implements RecommendService {
    
    @Autowired
    private SingerMapper singerMapper;
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Autowired
    private RecommendProperties recommendProperties;
    
    @Override
    public List<SingerVO> getHotRecommend(Integer limit) {
        // 基于收藏数和平均评分的综合排序
        List<Singer> singers = singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .orderByDesc(Singer::getFavoriteCount)
                        .orderByDesc(Singer::getAvgRating)
                        .last("LIMIT " + limit)
        );
        
        return singers.stream()
                .map(singer -> BeanUtil.copyProperties(singer, SingerVO.class))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SingerVO> getPersonalizedRecommend(Long userId, Integer limit) {
        // 获取用户收藏的歌手
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
        );
        
        if (favorites.isEmpty()) {
            // 如果用户没有收藏，返回热门推荐
            return getHotRecommend(limit);
        }
        
        // 获取用户收藏的歌手的流派
        Set<Long> favoriteSingerIds = favorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());
        
        List<Singer> favoriteSingers = singerMapper.selectBatchIds(favoriteSingerIds);
        
        // 统计用户喜欢的流派
        Map<String, Long> genreCount = favoriteSingers.stream()
                .collect(Collectors.groupingBy(Singer::getGenre, Collectors.counting()));
        
        // 找出用户最喜欢的流派
        String favoriteGenre = genreCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        
        if (favoriteGenre == null) {
            return getHotRecommend(limit);
        }
        
        // 推荐相同流派但未收藏的歌手
        List<Singer> recommended = singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .eq(Singer::getGenre, favoriteGenre)
                        .notIn(!favoriteSingerIds.isEmpty(), Singer::getId, favoriteSingerIds)
                        .orderByDesc(Singer::getAvgRating)
                        .orderByDesc(Singer::getFavoriteCount)
                        .last("LIMIT " + limit)
        );
        
        // 如果推荐数量不够，补充热门推荐
        if (recommended.size() < limit) {
            int need = limit - recommended.size();
            List<Singer> hotSingers = singerMapper.selectList(
                    new LambdaQueryWrapper<Singer>()
                            .notIn(!favoriteSingerIds.isEmpty(), Singer::getId, favoriteSingerIds)
                            .orderByDesc(Singer::getFavoriteCount)
                            .last("LIMIT " + need)
            );
            recommended.addAll(hotSingers);
        }
        
        return recommended.stream()
                .map(singer -> BeanUtil.copyProperties(singer, SingerVO.class))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SingerVO> getSimilarSingers(Long singerId, Integer limit) {
        Singer singer = singerMapper.selectById(singerId);
        if (singer == null) {
            return Collections.emptyList();
        }
        
        // 推荐相同流派的其他歌手
        List<Singer> similar = singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .eq(Singer::getGenre, singer.getGenre())
                        .ne(Singer::getId, singerId)
                        .orderByDesc(Singer::getAvgRating)
                        .orderByDesc(Singer::getFavoriteCount)
                        .last("LIMIT " + limit)
        );
        
        return similar.stream()
                .map(s -> BeanUtil.copyProperties(s, SingerVO.class))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<RecommendSingerVO> getCollaborativeFilteringRecommend(Long userId, Integer limit) {
        // 1. 获取当前用户的收藏和评价
        List<Favorite> userFavorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
        );
        List<Review> userReviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .eq(Review::getStatus, 1) // 只考虑已通过的评价
        );
        
        if (userFavorites.isEmpty()) {
            // 如果用户没有任何行为，返回热门推荐
            return convertToRecommendVO(
                    singerMapper.selectList(
                            new LambdaQueryWrapper<Singer>()
                                    .orderByDesc(Singer::getFavoriteCount)
                                    .last("LIMIT " + limit)
                    ),
                    "HOT",
                    "热门推荐"
            );
        }
        
        Set<Long> userSingerIds = userFavorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());
        
        // 2. 获取所有其他用户
        List<Favorite> allFavorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .ne(Favorite::getUserId, userId)
        );
        
        // 按用户分组
        Map<Long, List<Favorite>> otherUsersFavorites = allFavorites.stream()
                .collect(Collectors.groupingBy(Favorite::getUserId));
        
        // 3. 计算用户相似度
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Map.Entry<Long, List<Favorite>> entry : otherUsersFavorites.entrySet()) {
            Long otherUserId = entry.getKey();
            List<Favorite> otherFavorites = entry.getValue();
            
            // 获取该用户的评价
            List<Review> otherReviews = reviewMapper.selectList(
                    new LambdaQueryWrapper<Review>()
                            .eq(Review::getUserId, otherUserId)
                            .eq(Review::getStatus, 1)
            );
            
            // 计算相似度
            double similarity = RecommendAlgorithm.calculateUserSimilarity(
                    userFavorites, userReviews,
                    otherFavorites, otherReviews,
                    recommendProperties.getDecay().getHalfLifeDays(),
                    recommendProperties.getWeights().getUserSimCosine(),
                    recommendProperties.getWeights().getUserSimJaccard()
            );
            
            if (similarity > 0.1) { // 只保留相似度较高的用户
                userSimilarities.put(otherUserId, similarity);
            }
        }
        
        // 4. 找出最相似的用户（Top 10）
        List<Long> similarUserIds = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        if (similarUserIds.isEmpty()) {
            // 如果没有相似用户，返回基于内容的推荐
            return getContentBasedRecommend(userId, limit);
        }
        int similarUserCount = similarUserIds.size();
        
        // 5. 获取相似用户喜欢的歌手（但当前用户未收藏）
        Map<Long, Double> singerScores = new HashMap<>();
        for (Long similarUserId : similarUserIds) {
            double userSimilarity = userSimilarities.get(similarUserId);
            
            List<Favorite> similarUserFavorites = otherUsersFavorites.get(similarUserId);
            for (Favorite fav : similarUserFavorites) {
                Long singerId = fav.getSingerId();
                
                // 如果当前用户未收藏
                if (!userSingerIds.contains(singerId)) {
                    double timeWeight = RecommendAlgorithm.timeDecay(
                            fav.getCreateTime(),
                            recommendProperties.getDecay().getHalfLifeDays()
                    );
                    singerScores.put(singerId, 
                            singerScores.getOrDefault(singerId, 0.0) + userSimilarity * timeWeight);
                }
            }
        }
        
        // 6. 按得分排序并获取歌手信息
        List<Long> recommendedSingerIds = singerScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit * 2) // 多获取一些，用于后续过滤
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        if (recommendedSingerIds.isEmpty()) {
            return getContentBasedRecommend(userId, limit);
        }
        
        List<Singer> recommendedSingers = singerMapper.selectBatchIds(recommendedSingerIds);
        
        // 7. 计算最终推荐得分（结合歌手自身质量）
        List<RecommendSingerVO> result = new ArrayList<>();
        for (Singer singer : recommendedSingers) {
            RecommendSingerVO vo = BeanUtil.copyProperties(singer, RecommendSingerVO.class);
            
            double cfScore = singerScores.getOrDefault(singer.getId(), 0.0);
            double qualityScore = RecommendAlgorithm.calculateSingerScore(singer);
            
            double cfWeight = clamp01(recommendProperties.getWeights().getCfScore());
            double finalScore = cfScore * cfWeight + qualityScore * (1.0 - cfWeight);
            
            vo.setRecommendScore(finalScore * 100); // 转换为0-100
            vo.setAlgorithmType("CF");
            vo.setRecommendReason(RecommendAlgorithm.getRecommendReason(
                    singer, "SIMILAR_USER", null));
            vo.setCfScore(cfScore);
            vo.setQualityScore(qualityScore);
            vo.setEvidence(buildCfEvidence(singer, similarUserCount, cfScore, qualityScore));
            
            result.add(vo);
        }
        
        // 8. 排序并限制数量
        result.sort(Comparator.comparing(RecommendSingerVO::getRecommendScore).reversed());
        
        // 9. 多样化处理
        return diversifyByGenre(result, limit);
    }
    
    @Override
    public List<RecommendSingerVO> getContentBasedRecommend(Long userId, Integer limit) {
        // 1. 获取用户收藏的歌手
        List<Favorite> userFavorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
        );
        
        if (userFavorites.isEmpty()) {
            // 返回高评分歌手
            return convertToRecommendVO(
                    singerMapper.selectList(
                            new LambdaQueryWrapper<Singer>()
                                    .orderByDesc(Singer::getAvgRating)
                                    .last("LIMIT " + limit)
                    ),
                    "CB",
                    "高分推荐"
            );
        }
        
        Set<Long> userSingerIds = userFavorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());
        
        List<Singer> favoriteSingers = singerMapper.selectBatchIds(userSingerIds);
        List<Review> userReviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .eq(Review::getStatus, 1)
        );
        Map<Long, Review> reviewMap = userReviews.stream()
                .collect(Collectors.toMap(Review::getSingerId, r -> r, (v1, v2) -> v1));
        Map<Long, Double> preferenceWeight = new HashMap<>();
        for (Favorite fav : userFavorites) {
            double weight = RecommendAlgorithm.timeDecay(
                    fav.getCreateTime(),
                    recommendProperties.getDecay().getHalfLifeDays()
            );
            Review review = reviewMap.get(fav.getSingerId());
            if (review != null && review.getRating() != null) {
                double reviewWeight = RecommendAlgorithm.timeDecay(
                        review.getCreateTime(),
                        recommendProperties.getDecay().getHalfLifeDays()
                )
                        * (review.getRating() / 5.0);
                weight = Math.max(weight, reviewWeight);
            }
            preferenceWeight.put(fav.getSingerId(), weight);
        }
        
        // 2. 获取所有候选歌手（未收藏的）
        List<Singer> candidateSingers = singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .notIn(!userSingerIds.isEmpty(), Singer::getId, userSingerIds)
        );
        
        // 3. 计算每个候选歌手与用户收藏歌手的相似度
        Map<Long, Double> singerScores = new HashMap<>();
        Map<Long, Double> contentScoreMap = new HashMap<>();
        for (Singer candidate : candidateSingers) {
            double weightedSum = 0.0;
            double weightTotal = 0.0;
            
            // 计算与用户偏好歌手的加权相似度（越近越重要）
            for (Singer favorite : favoriteSingers) {
                double similarity = RecommendAlgorithm.calculateContentSimilarity(
                        favorite, candidate);
                double weight = preferenceWeight.getOrDefault(favorite.getId(), 0.8);
                weightedSum += similarity * weight;
                weightTotal += weight;
            }
            
            double contentScore = weightTotal > 0 ? weightedSum / weightTotal : 0.0;
            contentScoreMap.put(candidate.getId(), contentScore);
            
            // 综合内容相似度和歌手质量
            double qualityScore = RecommendAlgorithm.calculateSingerScore(candidate);
            double contentWeight = clamp01(recommendProperties.getWeights().getContentScore());
            double finalScore = contentScore * contentWeight + qualityScore * (1.0 - contentWeight);
            
            singerScores.put(candidate.getId(), finalScore);
        }
        
        // 4. 排序获取Top N
        List<Long> topSingerIds = singerScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit * 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Singer> recommendedSingers = singerMapper.selectBatchIds(topSingerIds);
        
        // 5. 构建推荐结果
        List<RecommendSingerVO> result = new ArrayList<>();
        for (Singer singer : recommendedSingers) {
            RecommendSingerVO vo = BeanUtil.copyProperties(singer, RecommendSingerVO.class);
            
            double score = singerScores.get(singer.getId());
            vo.setRecommendScore(score * 100);
            vo.setAlgorithmType("CB");
            vo.setContentScore(contentScoreMap.getOrDefault(singer.getId(), 0.0));
            vo.setQualityScore(RecommendAlgorithm.calculateSingerScore(singer));
            
            // 生成推荐理由
            String reason = "CONTENT_BASED";
            Object details = null;
            
            // 检查是否同流派
            for (Singer fav : favoriteSingers) {
                if (fav.getGenre() != null && fav.getGenre().equals(singer.getGenre())) {
                    reason = "SIMILAR_GENRE";
                    details = singer.getGenre();
                    break;
                }
            }
            
            vo.setRecommendReason(RecommendAlgorithm.getRecommendReason(
                    singer, reason, details));
            vo.setEvidence(buildCbEvidence(singer, vo.getContentScore(), vo.getQualityScore(), reason, details));
            
            result.add(vo);
        }
        
        // 6. 多样化并返回
        result.sort(Comparator.comparing(RecommendSingerVO::getRecommendScore).reversed());
        return diversifyByGenre(result, limit);
    }
    
    @Override
    public List<RecommendSingerVO> getHybridRecommend(Long userId, Integer limit) {
        // 1. 分别获取协同过滤和基于内容的推荐（各获取limit个）
        List<RecommendSingerVO> cfRecommend = getCollaborativeFilteringRecommend(userId, limit);
        List<RecommendSingerVO> cbRecommend = getContentBasedRecommend(userId, limit);
        
        // 2. 合并结果，去重
        Map<Long, RecommendSingerVO> mergedMap = new HashMap<>();
        
        double hybridCf = clamp01(recommendProperties.getWeights().getHybridCf());
        double hybridCb = clamp01(recommendProperties.getWeights().getHybridCb());
        double hybridSum = hybridCf + hybridCb;
        if (hybridSum <= 0) {
            hybridCf = 0.6;
            hybridCb = 0.4;
            hybridSum = 1.0;
        }
        hybridCf = hybridCf / hybridSum;
        hybridCb = hybridCb / hybridSum;
        
        // 协同过滤结果（权重可配置）
        for (RecommendSingerVO vo : cfRecommend) {
            vo.setAlgorithmType("HYBRID");
            vo.setRecommendScore(vo.getRecommendScore() * hybridCf);
            mergedMap.put(vo.getId(), vo);
        }
        
        // 基于内容结果（权重可配置）
        for (RecommendSingerVO vo : cbRecommend) {
            if (mergedMap.containsKey(vo.getId())) {
                // 如果已存在，累加得分
                RecommendSingerVO existing = mergedMap.get(vo.getId());
                existing.setRecommendScore(
                        existing.getRecommendScore() + vo.getRecommendScore() * hybridCb);
                existing.setRecommendReason("综合推荐（协同过滤 + 内容分析）");
                existing.setContentScore(vo.getContentScore());
                existing.setQualityScore(
                        Math.max(nvl(existing.getQualityScore()), nvl(vo.getQualityScore()))
                );
            } else {
                vo.setAlgorithmType("HYBRID");
                vo.setRecommendScore(vo.getRecommendScore() * hybridCb);
                vo.setRecommendReason("基于内容相似度推荐");
                mergedMap.put(vo.getId(), vo);
            }
        }
        
        // 3. 排序并返回
        List<RecommendSingerVO> result = new ArrayList<>(mergedMap.values());
        for (RecommendSingerVO vo : result) {
            vo.setEvidence(buildHybridEvidence(vo));
        }
        result.sort(Comparator.comparing(RecommendSingerVO::getRecommendScore).reversed());
        
        // 4. 多样化处理
        return diversifyByGenre(result, limit);
    }
    
    /**
     * 将Singer列表转换为RecommendSingerVO列表
     */
    private List<RecommendSingerVO> convertToRecommendVO(
            List<Singer> singers, String algorithmType, String reason) {
        return singers.stream()
                .map(singer -> {
                    RecommendSingerVO vo = BeanUtil.copyProperties(singer, RecommendSingerVO.class);
                    vo.setAlgorithmType(algorithmType);
                    vo.setRecommendReason(reason);
                    double qualityScore = RecommendAlgorithm.calculateSingerScore(singer);
                    vo.setQualityScore(qualityScore);
                    vo.setRecommendScore(qualityScore * 100);
                    vo.setEvidence(buildHotEvidence(singer, qualityScore));
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 多样性重排：避免推荐结果集中在同一流派
     */
    private List<RecommendSingerVO> diversifyByGenre(List<RecommendSingerVO> input, int limit) {
        if (input.size() <= limit) {
            return input;
        }
        
        List<RecommendSingerVO> result = new ArrayList<>();
        Map<String, Integer> genreCount = new HashMap<>();
        int maxPerGenre = Math.max(1, recommendProperties.getDiversify().getMaxPerGenre());
        
        for (RecommendSingerVO vo : input) {
            if (result.size() >= limit) {
                break;
            }
            String genre = vo.getGenre() == null ? "UNKNOWN" : vo.getGenre();
            int count = genreCount.getOrDefault(genre, 0);
            if (count < maxPerGenre) {
                result.add(vo);
                genreCount.put(genre, count + 1);
            }
        }
        
        for (RecommendSingerVO vo : input) {
            if (result.size() >= limit) {
                break;
            }
            if (!result.contains(vo)) {
                result.add(vo);
            }
        }
        
        return result;
    }
    
    private double clamp01(double value) {
        if (Double.isNaN(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
    
    private double nvl(Double value) {
        return value == null ? 0.0 : value;
    }
    
    private List<String> buildCfEvidence(Singer singer, int similarUserCount, double cfScore, double qualityScore) {
        List<String> evidence = new ArrayList<>();
        evidence.add("相似用户 " + similarUserCount + " 人也喜欢");
        if (singer.getGenre() != null) {
            evidence.add("流派：" + singer.getGenre());
        }
        if (singer.getAvgRating() != null) {
            evidence.add("评分 " + singer.getAvgRating());
        } else {
            evidence.add("质量分 " + String.format("%.2f", qualityScore));
        }
        return evidence;
    }
    
    private List<String> buildCbEvidence(Singer singer, double contentScore, double qualityScore, String reason, Object details) {
        List<String> evidence = new ArrayList<>();
        if ("SIMILAR_GENRE".equals(reason) && details != null) {
            evidence.add("同流派：" + details);
        } else if (singer.getCountry() != null) {
            evidence.add("地区：" + singer.getCountry());
        }
        evidence.add("内容相似度 " + String.format("%.2f", contentScore));
        evidence.add("质量分 " + String.format("%.2f", qualityScore));
        return evidence;
    }
    
    private List<String> buildHybridEvidence(RecommendSingerVO vo) {
        List<String> evidence = new ArrayList<>();
        evidence.add("协同过滤 + 内容分析");
        if (vo.getCfScore() != null) {
            evidence.add("CF 得分 " + String.format("%.2f", vo.getCfScore()));
        }
        if (vo.getContentScore() != null) {
            evidence.add("内容相似 " + String.format("%.2f", vo.getContentScore()));
        }
        if (vo.getQualityScore() != null) {
            evidence.add("质量分 " + String.format("%.2f", vo.getQualityScore()));
        }
        return evidence;
    }
    
    private List<String> buildHotEvidence(Singer singer, double qualityScore) {
        List<String> evidence = new ArrayList<>();
        if (singer.getFavoriteCount() != null) {
            evidence.add("收藏数 " + singer.getFavoriteCount());
        }
        if (singer.getAvgRating() != null) {
            evidence.add("评分 " + singer.getAvgRating());
        } else {
            evidence.add("质量分 " + String.format("%.2f", qualityScore));
        }
        return evidence;
    }
}
