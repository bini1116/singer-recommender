package com.singer.service;

import com.singer.dto.SingerSyncImportDTO;
import com.singer.vo.SingerBatchImportResultVO;
import com.singer.vo.SingerEnrichTaskVO;
import com.singer.vo.SingerSyncCandidateVO;
import com.singer.vo.SingerSyncPreviewVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminSingerSyncService {

    List<SingerSyncCandidateVO> searchCandidates(String keyword, Integer limit);

    SingerSyncPreviewVO buildPreview(String source, String sourceId, String artistName);

    SingerSyncPreviewVO importSinger(SingerSyncImportDTO importDTO);

    SingerBatchImportResultVO importFromFile(MultipartFile file, String mode);

    SingerBatchImportResultVO enrichMissingWorks(Integer limit);

    SingerEnrichTaskVO startEnrichMissingWorks(Integer limit);

    SingerEnrichTaskVO getEnrichTask(String taskId);
}
