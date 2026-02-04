package com.singer.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推荐歌手VO
 * 比普通的SingerVO多了推荐得分和理由
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RecommendSingerVO extends SingerVO {
    
    /**
     * 推荐得分（0-100）
     */
    private Double recommendScore;
    
    /**
     * 推荐理由
     */
    private String recommendReason;
    
    /**
     * 推荐算法类型
     * CF: 协同过滤
     * CB: 基于内容
     * HYBRID: 混合推荐
     * HOT: 热门推荐
     */
    private String algorithmType;
    
    /**
     * 相似度得分（仅用于相似推荐）
     */
    private Double similarityScore;

    /**
     * 推荐证据（用于可解释展示）
     */
    private java.util.List<String> evidence;

    /**
     * 协同过滤得分（用于可解释展示）
     */
    private Double cfScore;

    /**
     * 内容相似得分（用于可解释展示）
     */
    private Double contentScore;

    /**
     * 质量得分（评分/收藏/浏览综合）
     */
    private Double qualityScore;
}

