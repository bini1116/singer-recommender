package com.singer.service;

import com.singer.common.PageInfo;
import com.singer.dto.AdminRecommendBatchRefreshDTO;
import com.singer.dto.AdminRecommendQueryDTO;
import com.singer.dto.RecommendConfigUpdateDTO;
import com.singer.vo.AdminRecommendRunLogVO;
import com.singer.vo.RecommendConfigVO;
import com.singer.vo.RecommendSingerVO;

import java.util.List;

public interface AdminRecommendService {

    List<RecommendSingerVO> previewRecommendations(Long adminUserId, AdminRecommendQueryDTO queryDTO);

    Integer batchRefresh(Long adminUserId, AdminRecommendBatchRefreshDTO batchRefreshDTO);

    RecommendConfigVO getConfig();

    RecommendConfigVO updateConfig(RecommendConfigUpdateDTO updateDTO);

    PageInfo<AdminRecommendRunLogVO> getLogs(Integer page, Integer size, Long userId, String algorithmType);
}
