package com.singer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.singer.common.PageInfo;
import com.singer.config.RecommendProperties;
import com.singer.dto.AdminRecommendBatchRefreshDTO;
import com.singer.dto.AdminRecommendQueryDTO;
import com.singer.dto.RecommendConfigUpdateDTO;
import com.singer.entity.RecommendRunLog;
import com.singer.entity.Singer;
import com.singer.exception.BusinessException;
import com.singer.mapper.RecommendRunLogMapper;
import com.singer.mapper.SingerMapper;
import com.singer.service.AdminRecommendService;
import com.singer.service.RecommendService;
import com.singer.util.RecommendAlgorithm;
import com.singer.vo.AdminRecommendRunLogVO;
import com.singer.vo.RecommendConfigVO;
import com.singer.vo.RecommendSingerVO;
import com.singer.vo.SingerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class AdminRecommendServiceImpl implements AdminRecommendService {

    @Autowired
    private RecommendService recommendService;

    @Autowired
    private RecommendProperties recommendProperties;

    @Autowired
    private RecommendRunLogMapper recommendRunLogMapper;

    @Autowired
    private SingerMapper singerMapper;

    @Override
    public List<RecommendSingerVO> previewRecommendations(Long adminUserId, AdminRecommendQueryDTO queryDTO) {
        long startedAt = System.currentTimeMillis();
        String algorithmType = normalizeAlgorithmType(queryDTO.getAlgorithmType());
        try {
            List<RecommendSingerVO> records = switch (algorithmType) {
                case "CF" -> recommendService.getCollaborativeFilteringRecommend(queryDTO.getUserId(), safeLimit(queryDTO.getLimit()));
                case "CB" -> recommendService.getContentBasedRecommend(queryDTO.getUserId(), safeLimit(queryDTO.getLimit()));
                case "HYBRID" -> recommendService.getHybridRecommend(queryDTO.getUserId(), safeLimit(queryDTO.getLimit()));
                case "HOT" -> convertSimpleResults(recommendService.getHotRecommend(safeLimit(queryDTO.getLimit())), "HOT", "热门推荐");
                case "PERSONALIZED" -> convertSimpleResults(recommendService.getPersonalizedRecommend(queryDTO.getUserId(), safeLimit(queryDTO.getLimit())), "PERSONALIZED", "个性化推荐");
                default -> throw new BusinessException(400, "不支持的算法类型");
            };
            records.sort(Comparator.comparing((RecommendSingerVO vo) -> vo.getRecommendScore() == null ? 0D : vo.getRecommendScore()).reversed());
            saveLog(adminUserId, queryDTO.getUserId(), algorithmType, queryDTO.getLimit(), records.size(), records.size(), "SUCCESS", "推荐预览成功", System.currentTimeMillis() - startedAt);
            return records;
        } catch (RuntimeException ex) {
            saveLog(adminUserId, queryDTO.getUserId(), algorithmType, queryDTO.getLimit(), 0, 0, "FAILED", ex.getMessage(), System.currentTimeMillis() - startedAt);
            throw ex;
        }
    }

    @Override
    public Integer batchRefresh(Long adminUserId, AdminRecommendBatchRefreshDTO batchRefreshDTO) {
        int successCount = 0;
        for (Long userId : batchRefreshDTO.getUserIds()) {
            try {
                AdminRecommendQueryDTO queryDTO = new AdminRecommendQueryDTO();
                queryDTO.setUserId(userId);
                queryDTO.setAlgorithmType(batchRefreshDTO.getAlgorithmType());
                queryDTO.setLimit(batchRefreshDTO.getLimit());
                previewRecommendations(adminUserId, queryDTO);
                successCount++;
            } catch (RuntimeException ignore) {
                // 单个用户失败时保留日志，继续处理后续用户
            }
        }
        return successCount;
    }

    @Override
    public RecommendConfigVO getConfig() {
        RecommendConfigVO configVO = new RecommendConfigVO();
        configVO.setCfScore(recommendProperties.getWeights().getCfScore());
        configVO.setContentScore(recommendProperties.getWeights().getContentScore());
        configVO.setHybridCf(recommendProperties.getWeights().getHybridCf());
        configVO.setHybridCb(recommendProperties.getWeights().getHybridCb());
        configVO.setHalfLifeDays(recommendProperties.getDecay().getHalfLifeDays());
        configVO.setMaxPerGenre(recommendProperties.getDiversify().getMaxPerGenre());
        return configVO;
    }

    @Override
    public RecommendConfigVO updateConfig(RecommendConfigUpdateDTO updateDTO) {
        if (updateDTO.getCfScore() != null) {
            recommendProperties.getWeights().setCfScore(clamp01(updateDTO.getCfScore()));
        }
        if (updateDTO.getContentScore() != null) {
            recommendProperties.getWeights().setContentScore(clamp01(updateDTO.getContentScore()));
        }
        if (updateDTO.getHybridCf() != null) {
            recommendProperties.getWeights().setHybridCf(clamp01(updateDTO.getHybridCf()));
        }
        if (updateDTO.getHybridCb() != null) {
            recommendProperties.getWeights().setHybridCb(clamp01(updateDTO.getHybridCb()));
        }
        if (updateDTO.getHalfLifeDays() != null) {
            recommendProperties.getDecay().setHalfLifeDays(Math.max(1D, Math.min(365D, updateDTO.getHalfLifeDays())));
        }
        if (updateDTO.getMaxPerGenre() != null) {
            recommendProperties.getDiversify().setMaxPerGenre(Math.max(1, Math.min(10, updateDTO.getMaxPerGenre())));
        }
        return getConfig();
    }

    @Override
    public PageInfo<AdminRecommendRunLogVO> getLogs(Integer page, Integer size, Long userId, String algorithmType) {
        long safePage = page == null || page < 1 ? 1 : page;
        long safeSize = size == null || size < 1 ? 10 : size;
        Page<RecommendRunLog> pageParam = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<RecommendRunLog> queryWrapper = new LambdaQueryWrapper<RecommendRunLog>()
                .eq(userId != null, RecommendRunLog::getTargetUserId, userId)
                .eq(StrUtil.isNotBlank(algorithmType), RecommendRunLog::getAlgorithmType, normalizeAlgorithmType(algorithmType))
                .orderByDesc(RecommendRunLog::getCreatedTime);
        Page<RecommendRunLog> logPage = recommendRunLogMapper.selectPage(pageParam, queryWrapper);
        List<AdminRecommendRunLogVO> records = logPage.getRecords().stream()
                .map(item -> {
                    AdminRecommendRunLogVO vo = BeanUtil.copyProperties(item, AdminRecommendRunLogVO.class);
                    vo.setStatus(item.getRunStatus());
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageInfo<>(records, logPage.getTotal(), logPage.getSize(), logPage.getCurrent(), logPage.getPages());
    }

    private List<RecommendSingerVO> convertSimpleResults(List<SingerVO> singers, String algorithmType, String reason) {
        List<RecommendSingerVO> result = new ArrayList<>();
        for (SingerVO singerVO : singers) {
            RecommendSingerVO vo = BeanUtil.copyProperties(singerVO, RecommendSingerVO.class);
            vo.setAlgorithmType(algorithmType);
            vo.setRecommendReason(reason);
            Singer singer = singerMapper.selectById(singerVO.getId());
            if (singer != null) {
                double qualityScore = RecommendAlgorithm.calculateSingerScore(singer);
                vo.setQualityScore(qualityScore);
                vo.setRecommendScore(qualityScore * 100);
                vo.setEvidence(List.of(
                        "收藏数 " + (singer.getFavoriteCount() == null ? 0 : singer.getFavoriteCount()),
                        "评分 " + (singer.getAvgRating() == null ? 0 : singer.getAvgRating()),
                        "质量分 " + String.format("%.2f", qualityScore)
                ));
            }
            result.add(vo);
        }
        return result;
    }

    private void saveLog(Long adminUserId,
                         Long targetUserId,
                         String algorithmType,
                         Integer limit,
                         Integer candidateCount,
                         Integer resultCount,
                         String status,
                         String message,
                         Long durationMs) {
        RecommendRunLog log = new RecommendRunLog();
        log.setAdminUserId(adminUserId);
        log.setTargetUserId(targetUserId);
        log.setAlgorithmType(algorithmType);
        log.setLimitCount(safeLimit(limit));
        log.setCandidateCount(candidateCount);
        log.setResultCount(resultCount);
        log.setRunStatus(status);
        log.setMessage(StrUtil.maxLength(message, 255));
        log.setDurationMs(durationMs);
        log.setCreatedTime(LocalDateTime.now());
        recommendRunLogMapper.insert(log);
    }

    private String normalizeAlgorithmType(String algorithmType) {
        return StrUtil.blankToDefault(algorithmType, "HYBRID").trim().toUpperCase(Locale.ROOT);
    }

    private int safeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 10;
        }
        return Math.min(limit, 50);
    }

    private double clamp01(double value) {
        return Math.max(0D, Math.min(1D, value));
    }
}
