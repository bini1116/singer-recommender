package com.singer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 推荐算法配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "recommend")
public class RecommendProperties {
    
    private Decay decay = new Decay();
    private Weights weights = new Weights();
    private Diversify diversify = new Diversify();
    
    @Data
    public static class Decay {
        /**
         * 行为时间衰减半衰期（天）
         */
        private double halfLifeDays = 90;
    }
    
    @Data
    public static class Weights {
        /**
         * 协同过滤分数权重（质量分权重为 1 - cfScore）
         */
        private double cfScore = 0.7;
        /**
         * 内容相似分数权重（质量分权重为 1 - contentScore）
         */
        private double contentScore = 0.6;
        /**
         * 混合推荐中 CF 权重
         */
        private double hybridCf = 0.6;
        /**
         * 混合推荐中 CB 权重
         */
        private double hybridCb = 0.4;
        /**
         * 用户相似度中余弦相似度权重
         */
        private double userSimCosine = 0.7;
        /**
         * 用户相似度中 Jaccard 相似度权重
         */
        private double userSimJaccard = 0.3;
    }
    
    @Data
    public static class Diversify {
        /**
         * 多样性重排：每个流派最多保留数量
         */
        private int maxPerGenre = 3;
    }
}
