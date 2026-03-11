package com.singer.controller;

import com.singer.common.PageInfo;
import com.singer.common.Result;
import com.singer.dto.AdminBatchUserStatusDTO;
import com.singer.dto.AdminRecommendBatchRefreshDTO;
import com.singer.dto.AdminRecommendQueryDTO;
import com.singer.dto.RecommendConfigUpdateDTO;
import com.singer.dto.SingerSyncImportDTO;
import com.singer.dto.UserStatusDTO;
import com.singer.service.AdminRecommendService;
import com.singer.service.AdminSingerSyncService;
import com.singer.service.UserService;
import com.singer.vo.AdminStatsVO;
import com.singer.vo.AdminRecommendRunLogVO;
import com.singer.vo.RecommendConfigVO;
import com.singer.vo.RecommendSingerVO;
import com.singer.vo.SingerBatchImportResultVO;
import com.singer.vo.SingerEnrichTaskVO;
import com.singer.vo.SingerSyncCandidateVO;
import com.singer.vo.SingerSyncPreviewVO;
import com.singer.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 管理后台Controller
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AdminSingerSyncService adminSingerSyncService;

    @Autowired
    private AdminRecommendService adminRecommendService;

    @GetMapping("/users")
    public Result<PageInfo<UserVO>> getUsers(@RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer size,
                                             @RequestParam(required = false) String keyword,
                                             HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(userService.getUsers(page, size, keyword));
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id,
                                         @RequestBody @Valid UserStatusDTO statusDTO,
                                         HttpServletRequest request) {
        ensureAdmin(request);
        Long adminUserId = (Long) request.getAttribute("userId");
        userService.updateUserStatus(adminUserId, id, statusDTO.getStatus());
        return Result.success("操作成功", null);
    }

    @PutMapping("/users/batch-status")
    public Result<Void> updateUsersBatchStatus(@RequestBody @Valid AdminBatchUserStatusDTO batchDTO,
                                               HttpServletRequest request) {
        ensureAdmin(request);
        Long adminUserId = (Long) request.getAttribute("userId");
        for (Long userId : batchDTO.getUserIds()) {
            userService.updateUserStatus(adminUserId, userId, batchDTO.getStatus());
        }
        return Result.success("批量操作成功", null);
    }

    @GetMapping("/statistics")
    public Result<AdminStatsVO> getStatistics(HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(userService.getAdminStatistics());
    }

    @GetMapping("/singer-sync/search")
    public Result<List<SingerSyncCandidateVO>> searchSingerCandidates(@RequestParam String keyword,
                                                                      @RequestParam(defaultValue = "8") Integer limit,
                                                                      HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(adminSingerSyncService.searchCandidates(keyword, limit));
    }

    @PostMapping("/singer-sync/preview")
    public Result<SingerSyncPreviewVO> previewSingerImport(@RequestBody @Valid SingerSyncImportDTO importDTO,
                                                           HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(adminSingerSyncService.buildPreview(importDTO.getSource(), importDTO.getSourceId(), importDTO.getArtistName()));
    }

    @PostMapping("/singer-sync/import")
    public Result<SingerSyncPreviewVO> importSinger(@RequestBody @Valid SingerSyncImportDTO importDTO,
                                                    HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success("导入成功", adminSingerSyncService.importSinger(importDTO));
    }

    @PostMapping(value = "/singer-sync/import-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<SingerBatchImportResultVO> importSingerByFile(@RequestPart("file") MultipartFile file,
                                                                @RequestParam(defaultValue = "UPSERT") String mode,
                                                                HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success("批量导入完成", adminSingerSyncService.importFromFile(file, mode));
    }

    @PostMapping("/singer-sync/enrich-missing-works")
    public Result<SingerEnrichTaskVO> enrichMissingWorks(@RequestParam(defaultValue = "300") Integer limit,
                                                         HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success("资料补全任务已启动", adminSingerSyncService.startEnrichMissingWorks(limit));
    }

    @GetMapping("/singer-sync/enrich-missing-works/{taskId}")
    public Result<SingerEnrichTaskVO> getEnrichTask(@PathVariable String taskId,
                                                    HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(adminSingerSyncService.getEnrichTask(taskId));
    }

    @GetMapping("/recommendations/preview")
    public Result<List<RecommendSingerVO>> previewRecommendations(@Valid AdminRecommendQueryDTO queryDTO,
                                                                  HttpServletRequest request) {
        ensureAdmin(request);
        Long adminUserId = (Long) request.getAttribute("userId");
        return Result.success(adminRecommendService.previewRecommendations(adminUserId, queryDTO));
    }

    @PostMapping("/recommendations/batch-refresh")
    public Result<Integer> batchRefreshRecommendations(@RequestBody @Valid AdminRecommendBatchRefreshDTO batchRefreshDTO,
                                                       HttpServletRequest request) {
        ensureAdmin(request);
        Long adminUserId = (Long) request.getAttribute("userId");
        return Result.success("批量刷新完成", adminRecommendService.batchRefresh(adminUserId, batchRefreshDTO));
    }

    @GetMapping("/recommendations/config")
    public Result<RecommendConfigVO> getRecommendationConfig(HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(adminRecommendService.getConfig());
    }

    @PutMapping("/recommendations/config")
    public Result<RecommendConfigVO> updateRecommendationConfig(@RequestBody RecommendConfigUpdateDTO updateDTO,
                                                                HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success("推荐参数已更新", adminRecommendService.updateConfig(updateDTO));
    }

    @GetMapping("/recommendations/logs")
    public Result<PageInfo<AdminRecommendRunLogVO>> getRecommendationLogs(@RequestParam(defaultValue = "1") Integer page,
                                                                          @RequestParam(defaultValue = "10") Integer size,
                                                                          @RequestParam(required = false) Long userId,
                                                                          @RequestParam(required = false) String algorithmType,
                                                                          HttpServletRequest request) {
        ensureAdmin(request);
        return Result.success(adminRecommendService.getLogs(page, size, userId, algorithmType));
    }

    private void ensureAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            throw new com.singer.exception.BusinessException(403, "无权限操作");
        }
    }
}
