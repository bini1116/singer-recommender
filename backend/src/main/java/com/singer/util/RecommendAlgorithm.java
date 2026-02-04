package com.singer.util;

import com.singer.entity.Favorite;
import com.singer.entity.Review;
import com.singer.entity.Singer;

import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐算法工具类
 * 包含用户相似度计算、内容相似度计算等方法
 */
public class RecommendAlgorithm {
    
    /**
     * 计算两个用户的相似度
     * 主要看他们收藏和评价的歌手有多相似
     */
    public static double calculateUserSimilarity(
            List<Favorite> user1Favorites, List<Review> user1Reviews,
            List<Favorite> user2Favorites, List<Review> user2Reviews) {
        return calculateUserSimilarity(
                user1Favorites, user1Reviews,
                user2Favorites, user2Reviews,
                90, 0.7, 0.3
        );
    }
    
    /**
     * 计算两个用户的相似度（可配置权重与时间衰减）
     */
    public static double calculateUserSimilarity(
            List<Favorite> user1Favorites, List<Review> user1Reviews,
            List<Favorite> user2Favorites, List<Review> user2Reviews,
            double halfLifeDays, double cosineWeight, double jaccardWeight) {
        
        // 先获取两个用户收藏的歌手
        Set<Long> user1Singers = user1Favorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());
        Set<Long> user2Singers = user2Favorites.stream()
                .map(Favorite::getSingerId)
                .collect(Collectors.toSet());
        
        // 找出共同收藏的歌手
        Set<Long> commonSingers = new HashSet<>(user1Singers);
        commonSingers.retainAll(user2Singers);
        
        // 如果没有共同收藏，说明完全不相似
        if (commonSingers.isEmpty()) {
            return 0.0;
        }
        
        // 把评价转成Map方便查找
        Map<Long, Double> user1Ratings = user1Reviews.stream()
                .collect(Collectors.toMap(Review::getSingerId, 
                        review -> review.getRating().doubleValue(),
                        (v1, v2) -> v1));
        Map<Long, Double> user2Ratings = user2Reviews.stream()
                .collect(Collectors.toMap(Review::getSingerId, 
                        review -> review.getRating().doubleValue(),
                        (v1, v2) -> v1));
        
        // 收藏与评价时间权重（越新越重要）
        Map<Long, Double> user1FavoriteWeight = user1Favorites.stream()
                .collect(Collectors.toMap(Favorite::getSingerId,
                        fav -> timeDecay(fav.getCreateTime(), halfLifeDays),
                        (v1, v2) -> Math.max(v1, v2)));
        Map<Long, Double> user2FavoriteWeight = user2Favorites.stream()
                .collect(Collectors.toMap(Favorite::getSingerId,
                        fav -> timeDecay(fav.getCreateTime(), halfLifeDays),
                        (v1, v2) -> Math.max(v1, v2)));
        Map<Long, Double> user1ReviewWeight = user1Reviews.stream()
                .collect(Collectors.toMap(Review::getSingerId,
                        review -> timeDecay(review.getCreateTime(), halfLifeDays),
                        (v1, v2) -> Math.max(v1, v2)));
        Map<Long, Double> user2ReviewWeight = user2Reviews.stream()
                .collect(Collectors.toMap(Review::getSingerId,
                        review -> timeDecay(review.getCreateTime(), halfLifeDays),
                        (v1, v2) -> Math.max(v1, v2)));
        
        // 用余弦相似度公式计算
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        double commonWeightSum = 0.0;
        for (Long singerId : commonSingers) {
            double rating1 = user1Ratings.getOrDefault(singerId, 3.0);
            double rating2 = user2Ratings.getOrDefault(singerId, 3.0);
            
            double w1 = Math.max(
                    user1ReviewWeight.getOrDefault(singerId, 0.8),
                    user1FavoriteWeight.getOrDefault(singerId, 0.8)
            );
            double w2 = Math.max(
                    user2ReviewWeight.getOrDefault(singerId, 0.8),
                    user2FavoriteWeight.getOrDefault(singerId, 0.8)
            );
            double w = (w1 + w2) / 2.0;
            commonWeightSum += w;
            
            dotProduct += rating1 * rating2 * w;
            norm1 += rating1 * rating1 * w;
            norm2 += rating2 * rating2 * w;
        }
        
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        
        // 算出余弦相似度
        double cosineSimilarity = dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
        
        // 再算Jaccard相似度（看共同收藏占总收藏的比例）
        Set<Long> union = new HashSet<>(user1Singers);
        union.addAll(user2Singers);
        double jaccardSimilarity = (double) commonSingers.size() / union.size();
        
        // 把两个得分按权重合并，并加入时序权重
        double weightSum = cosineWeight + jaccardWeight;
        double cosineW = weightSum > 0 ? cosineWeight / weightSum : 0.7;
        double jaccardW = weightSum > 0 ? jaccardWeight / weightSum : 0.3;
        double baseSimilarity = cosineSimilarity * cosineW + jaccardSimilarity * jaccardW;
        double recencyBoost = commonWeightSum > 0 ? commonWeightSum / commonSingers.size() : 0.8;
        return baseSimilarity * recencyBoost;
    }
    
    /**
     * 计算两个歌手的相似度
     * 从流派、国家、年代、评分几个方面来看
     */
    public static double calculateContentSimilarity(Singer singer1, Singer singer2) {
        double genreSimilarity = 0.0;
        double countrySimilarity = 0.0;
        double ageSimilarity = 0.0;
        double ratingSimilarity = 0.0;
        
        // 1. 流派相似度（权重40%）
        if (singer1.getGenre() != null && singer2.getGenre() != null) {
            if (singer1.getGenre().equals(singer2.getGenre())) {
                genreSimilarity = 1.0;
            } else {
                // 可以扩展：定义流派之间的相似度矩阵
                genreSimilarity = 0.0;
            }
        }
        
        // 2. 国家/地区相似度（权重20%）
        if (singer1.getCountry() != null && singer2.getCountry() != null) {
            if (singer1.getCountry().equals(singer2.getCountry())) {
                countrySimilarity = 1.0;
            } else {
                countrySimilarity = 0.0;
            }
        }
        
        // 3. 年代相似度（权重20%）
        if (singer1.getBirthDate() != null && singer2.getBirthDate() != null) {
            int yearsDiff = Math.abs(Period.between(singer1.getBirthDate(), 
                    singer2.getBirthDate()).getYears());
            // 年龄差距越小，相似度越高
            ageSimilarity = Math.max(0, 1.0 - yearsDiff / 50.0);
        }
        
        // 4. 评分相似度（权重20%）
        if (singer1.getAvgRating() != null && singer2.getAvgRating() != null) {
            double ratingDiff = Math.abs(
                    singer1.getAvgRating().doubleValue() - 
                    singer2.getAvgRating().doubleValue()
            );
            // 评分差距越小，相似度越高
            ratingSimilarity = Math.max(0, 1.0 - ratingDiff / 5.0);
        }
        
        // 加权计算总相似度
        return genreSimilarity * 0.4 + 
               countrySimilarity * 0.2 + 
               ageSimilarity * 0.2 + 
               ratingSimilarity * 0.2;
    }
    
    /**
     * 计算歌手的推荐得分
     * 综合考虑：平均评分、收藏数、浏览量
     * 
     * @param singer 歌手
     * @return 推荐得分
     */
    public static double calculateSingerScore(Singer singer) {
        double ratingScore = 0.0;
        double favoriteScore = 0.0;
        double viewScore = 0.0;
        
        // 评分得分（权重50%）
        if (singer.getAvgRating() != null) {
            ratingScore = singer.getAvgRating().doubleValue() / 5.0; // 归一化到0-1
        }
        
        // 收藏得分（权重30%）
        if (singer.getFavoriteCount() != null && singer.getFavoriteCount() > 0) {
            // 使用对数缩放，避免热门歌手占据绝对优势
            favoriteScore = Math.log10(singer.getFavoriteCount() + 1) / 3.0;
            favoriteScore = Math.min(1.0, favoriteScore); // 限制在0-1之间
        }
        
        // 浏览量得分（权重20%）
        if (singer.getViewCount() != null && singer.getViewCount() > 0) {
            viewScore = Math.log10(singer.getViewCount() + 1) / 4.0;
            viewScore = Math.min(1.0, viewScore);
        }
        
        // 加权计算
        return ratingScore * 0.5 + favoriteScore * 0.3 + viewScore * 0.2;
    }
    
    /**
     * 时间衰减函数（半衰期）
     * @param time 行为时间
     * @param halfLifeDays 半衰期（天）
     * @return 0-1 权重
     */
    public static double timeDecay(LocalDateTime time, double halfLifeDays) {
        if (time == null) {
            return 0.8;
        }
        long days = Math.abs(ChronoUnit.DAYS.between(time, LocalDateTime.now()));
        double lambda = Math.log(2) / halfLifeDays;
        double weight = Math.exp(-lambda * days);
        return Math.max(0.2, Math.min(1.0, weight));
    }
    
    /**
     * 获取推荐理由
     * 
     * @param singer 被推荐的歌手
     * @param reason 推荐原因类型
     * @param details 详细信息
     * @return 推荐理由文本
     */
    public static String getRecommendReason(Singer singer, String reason, Object details) {
        switch (reason) {
            case "SIMILAR_USER":
                return "和你口味相似的用户也喜欢这位歌手";
            case "SIMILAR_GENRE":
                return "与你收藏的 " + details + " 风格歌手相似";
            case "SAME_COUNTRY":
                return "来自 " + singer.getCountry() + " 的优秀歌手";
            case "HIGH_RATING":
                return "高分推荐（评分 " + singer.getAvgRating() + "）";
            case "POPULAR":
                return "热门推荐（" + singer.getFavoriteCount() + " 人收藏）";
            case "CONTENT_BASED":
                return "基于内容相似度推荐";
            case "HYBRID":
                return "综合算法推荐";
            default:
                return "为你推荐";
        }
    }
    
    /**
     * 对推荐结果进行多样性处理
     * 避免推荐结果过于单一（比如全是同一流派）
     * 
     * @param singers 候选歌手列表
     * @param limit 最终返回数量
     * @return 多样化后的歌手列表
     */
    public static List<Singer> diversifyRecommendations(List<Singer> singers, int limit) {
        if (singers.size() <= limit) {
            return singers;
        }
        
        List<Singer> result = new ArrayList<>();
        Map<String, Integer> genreCount = new HashMap<>();
        
        // 第一遍：每个流派最多选3个
        for (Singer singer : singers) {
            if (result.size() >= limit) {
                break;
            }
            
            String genre = singer.getGenre();
            int count = genreCount.getOrDefault(genre, 0);
            
            if (count < 3) {
                result.add(singer);
                genreCount.put(genre, count + 1);
            }
        }
        
        // 第二遍：如果还不够，继续添加
        for (Singer singer : singers) {
            if (result.size() >= limit) {
                break;
            }
            if (!result.contains(singer)) {
                result.add(singer);
            }
        }
        
        return result;
    }
}

