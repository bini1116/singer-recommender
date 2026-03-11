package com.singer.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.singer.dto.SingerSyncImportDTO;
import com.singer.entity.Singer;
import com.singer.exception.BusinessException;
import com.singer.mapper.SingerMapper;
import com.singer.service.AdminSingerSyncService;
import com.singer.util.ExternalMusicApiClient;
import com.singer.vo.SingerEnrichTaskVO;
import com.singer.vo.SingerBatchImportMessageVO;
import com.singer.vo.SingerBatchImportResultVO;
import com.singer.vo.SingerSyncCandidateVO;
import com.singer.vo.SingerSyncPreviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AdminSingerSyncServiceImpl implements AdminSingerSyncService {

    private static final Logger log = LoggerFactory.getLogger(AdminSingerSyncServiceImpl.class);
    private static final String DEFAULT_SINGER_AVATAR = "/avatar/singer_default.svg";
    private static final String EMPTY_JSON_ARRAY = "[]";
    private static final String ENRICH_FILE_NAME = "missing-works";
    private static final String ENRICH_MODE = "ENRICH";
    private static final String TASK_PENDING = "PENDING";
    private static final String TASK_RUNNING = "RUNNING";
    private static final String TASK_COMPLETED = "COMPLETED";
    private static final String TASK_FAILED = "FAILED";

    @Autowired
    private ExternalMusicApiClient externalMusicApiClient;

    @Autowired
    private SingerMapper singerMapper;

    private final Object enrichTaskLock = new Object();
    private final AtomicReference<String> activeEnrichTaskId = new AtomicReference<>();
    private final ConcurrentMap<String, EnrichTaskState> enrichTasks = new ConcurrentHashMap<>();
    private final ExecutorService enrichExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "admin-singer-enrich");
        thread.setDaemon(true);
        return thread;
    });

    @PreDestroy
    public void shutdownEnrichExecutor() {
        enrichExecutor.shutdownNow();
    }

    @Override
    public List<SingerSyncCandidateVO> searchCandidates(String keyword, Integer limit) {
        if (StrUtil.isBlank(keyword)) {
            throw new BusinessException(400, "搜索关键词不能为空");
        }
        return externalMusicApiClient.searchArtists(keyword.trim(), limit);
    }

    @Override
    public SingerSyncPreviewVO buildPreview(String source, String sourceId, String artistName) {
        if (StrUtil.isBlank(sourceId) && StrUtil.isBlank(artistName)) {
            throw new BusinessException(400, "来源ID或歌手名称至少提供一个");
        }

        JSONObject musicBrainzArtist = StrUtil.isNotBlank(sourceId)
                ? externalMusicApiClient.getMusicBrainzArtistDetail(sourceId)
                : null;

        String resolvedName = artistName;
        if (musicBrainzArtist != null && StrUtil.isBlank(resolvedName)) {
            resolvedName = musicBrainzArtist.getString("name");
        }
        String musicBrainzId = firstNonBlank(
                "MUSICBRAINZ".equalsIgnoreCase(StrUtil.blankToDefault(source, "")) ? sourceId : null,
                musicBrainzArtist == null ? null : musicBrainzArtist.getString("id")
        );

        JSONObject audioDbArtist = externalMusicApiClient.getAudioDbArtistByName(resolvedName);
        JSONArray audioDbAlbums = externalMusicApiClient.getAudioDbAlbums(resolvedName);
        JSONArray audioDbTracks = externalMusicApiClient.getAudioDbTopTracks(resolvedName);
        JSONObject lastFmArtist = externalMusicApiClient.getLastFmArtistInfo(resolvedName, musicBrainzId);
        JSONArray lastFmAlbums = externalMusicApiClient.getLastFmTopAlbums(resolvedName, musicBrainzId, 8);
        JSONArray lastFmTracks = externalMusicApiClient.getLastFmTopTracks(resolvedName, musicBrainzId, 10);

        SingerSyncPreviewVO preview = new SingerSyncPreviewVO();
        preview.setSource(StrUtil.blankToDefault(source, "MUSICBRAINZ"));
        preview.setSourceId(sourceId);
        preview.setName(firstNonBlank(
                resolvedName,
                audioDbArtist == null ? null : audioDbArtist.getString("strArtist"),
                musicBrainzArtist == null ? null : musicBrainzArtist.getString("name")
        ));
        preview.setAvatar(firstNonBlank(
                audioDbArtist == null ? null : audioDbArtist.getString("strArtistThumb"),
                audioDbArtist == null ? null : audioDbArtist.getString("strArtistLogo"),
                extractLastFmImage(lastFmArtist)
        ));
        preview.setPhoto(firstNonBlank(
                audioDbArtist == null ? null : audioDbArtist.getString("strArtistFanart"),
                extractLastFmImage(lastFmArtist),
                preview.getAvatar()
        ));
        preview.setGenre(firstNonBlank(
                audioDbArtist == null ? null : audioDbArtist.getString("strGenre"),
                musicBrainzArtist == null ? null : extractMusicBrainzGenre(musicBrainzArtist),
                extractLastFmTag(lastFmArtist)
        ));
        preview.setCountry(firstNonBlank(
                audioDbArtist == null ? null : audioDbArtist.getString("strCountry"),
                musicBrainzArtist == null ? null : musicBrainzArtist.getString("country")
        ));
        preview.setDescription(firstNonBlank(
                audioDbArtist == null ? null : audioDbArtist.getString("strBiographyZH"),
                audioDbArtist == null ? null : audioDbArtist.getString("strBiographyEN"),
                extractLastFmBio(lastFmArtist),
                musicBrainzArtist == null ? null : musicBrainzArtist.getString("disambiguation")
        ));
        preview.setAlbums(buildAlbumsJson(audioDbAlbums, lastFmAlbums, musicBrainzArtist));
        preview.setSongs(buildSongsJson(audioDbTracks, lastFmTracks));

        Singer existingSinger = singerMapper.selectOne(
                new LambdaQueryWrapper<Singer>()
                        .eq(Singer::getName, preview.getName())
                        .last("LIMIT 1")
        );
        if (existingSinger != null) {
            preview.setDuplicate(true);
            preview.setExistingSingerId(existingSinger.getId());
            preview.setExistingSingerName(existingSinger.getName());
        } else {
            preview.setDuplicate(false);
        }

        return preview;
    }

    @Override
    public SingerSyncPreviewVO importSinger(SingerSyncImportDTO importDTO) {
        SingerSyncPreviewVO preview = buildPreview(importDTO.getSource(), importDTO.getSourceId(), importDTO.getArtistName());
        Singer singer;
        boolean updateMode = "update".equalsIgnoreCase(importDTO.getMode());

        if (updateMode) {
            Long singerId = importDTO.getExistingSingerId() != null ? importDTO.getExistingSingerId() : preview.getExistingSingerId();
            if (singerId == null) {
                throw new BusinessException(400, "未找到可更新的本地歌手");
            }
            singer = singerMapper.selectById(singerId);
            if (singer == null) {
                throw new BusinessException(404, "本地歌手不存在");
            }
        } else {
            if (Boolean.TRUE.equals(preview.getDuplicate())) {
                throw new BusinessException(400, "歌手已存在，请使用更新模式");
            }
            singer = new Singer();
            singer.setStatus(1);
            singer.setViewCount(0);
            singer.setFavoriteCount(0);
        }

        applyPreview(singer, preview);

        if (updateMode) {
            singerMapper.updateById(singer);
        } else {
            singerMapper.insert(singer);
            preview.setExistingSingerId(singer.getId());
            preview.setExistingSingerName(singer.getName());
        }
        return preview;
    }

    @Override
    public SingerBatchImportResultVO importFromFile(MultipartFile file, String mode) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要导入的文件");
        }

        String normalizedMode = normalizeImportMode(mode);
        SingerBatchImportResultVO result = new SingerBatchImportResultVO();
        result.setFileName(file.getOriginalFilename());
        result.setMode(normalizedMode);

        List<Map<String, String>> rows = parseImportRows(file);
        result.setTotalRows(rows.size());

        for (int index = 0; index < rows.size(); index++) {
            int rowNumber = index + 2;
            Map<String, String> row = rows.get(index);
            String singerName = lookupValue(row, "歌手名称", "歌手名", "歌手", "name", "singername");
            if (StrUtil.isBlank(singerName)) {
                appendImportMessage(result, rowNumber, null, "FAILED", "歌手名称不能为空");
                result.setFailedCount(result.getFailedCount() + 1);
                continue;
            }

            try {
                Singer existingSinger = findSingerByName(singerName.trim());
                Singer singer;
                String action;

                switch (normalizedMode) {
                    case "CREATE":
                        if (existingSinger != null) {
                            appendImportMessage(result, rowNumber, singerName, "SKIPPED", "歌手已存在，已跳过");
                            result.setSkippedCount(result.getSkippedCount() + 1);
                            continue;
                        }
                        singer = createSingerSkeleton();
                        action = "IMPORTED";
                        break;
                    case "UPDATE":
                        if (existingSinger == null) {
                            appendImportMessage(result, rowNumber, singerName, "SKIPPED", "本地不存在该歌手，无法更新");
                            result.setSkippedCount(result.getSkippedCount() + 1);
                            continue;
                        }
                        singer = existingSinger;
                        action = "UPDATED";
                        break;
                    default:
                        singer = existingSinger == null ? createSingerSkeleton() : existingSinger;
                        action = existingSinger == null ? "IMPORTED" : "UPDATED";
                        break;
                }

                applyImportRow(singer, row, singerName.trim());
                if ("IMPORTED".equals(action)) {
                    singerMapper.insert(singer);
                    result.setImportedCount(result.getImportedCount() + 1);
                    appendImportMessage(result, rowNumber, singerName, action, "已导入本地歌手库");
                } else {
                    singerMapper.updateById(singer);
                    result.setUpdatedCount(result.getUpdatedCount() + 1);
                    appendImportMessage(result, rowNumber, singerName, action, "已更新现有歌手资料");
                }
            } catch (RuntimeException ex) {
                result.setFailedCount(result.getFailedCount() + 1);
                appendImportMessage(result, rowNumber, singerName, "FAILED", StrUtil.blankToDefault(ex.getMessage(), "导入失败"));
            }
        }

        return result;
    }

    @Override
    public SingerBatchImportResultVO enrichMissingWorks(Integer limit) {
        int safeLimit = normalizeEnrichLimit(limit);
        return runEnrichBatch(findEnrichmentTargets(safeLimit), null);
    }

    @Override
    public SingerEnrichTaskVO startEnrichMissingWorks(Integer limit) {
        int safeLimit = normalizeEnrichLimit(limit);
        synchronized (enrichTaskLock) {
            EnrichTaskState activeTask = getActiveEnrichTaskState();
            if (activeTask != null) {
                return activeTask.snapshot();
            }

            EnrichTaskState taskState = new EnrichTaskState(UUID.randomUUID().toString(), safeLimit);
            enrichTasks.put(taskState.getTaskId(), taskState);
            activeEnrichTaskId.set(taskState.getTaskId());
            enrichExecutor.submit(() -> executeEnrichTask(taskState));
            return taskState.snapshot();
        }
    }

    @Override
    public SingerEnrichTaskVO getEnrichTask(String taskId) {
        if (StrUtil.isBlank(taskId)) {
            throw new BusinessException(400, "任务ID不能为空");
        }
        EnrichTaskState taskState = enrichTasks.get(taskId.trim());
        if (taskState == null) {
            throw new BusinessException(404, "补全任务不存在");
        }
        return taskState.snapshot();
    }

    private void applyPreview(Singer singer, SingerSyncPreviewVO preview) {
        if (StrUtil.isNotBlank(preview.getName())) {
            singer.setName(preview.getName());
        }
        if (StrUtil.isNotBlank(preview.getAvatar())) {
            singer.setAvatar(preview.getAvatar());
        }
        if (StrUtil.isNotBlank(preview.getPhoto())) {
            singer.setPhoto(preview.getPhoto());
        }
        if (StrUtil.isNotBlank(preview.getGenre())) {
            singer.setGenre(preview.getGenre());
        }
        if (StrUtil.isNotBlank(preview.getCountry())) {
            singer.setCountry(preview.getCountry());
        }
        if (StrUtil.isNotBlank(preview.getDescription())) {
            singer.setDescription(preview.getDescription());
        }
        if (StrUtil.isNotBlank(preview.getAlbums())) {
            singer.setAlbums(preview.getAlbums());
        }
        if (StrUtil.isNotBlank(preview.getSongs())) {
            singer.setSongs(preview.getSongs());
        }
        if (StrUtil.isBlank(singer.getBirthDate() == null ? null : singer.getBirthDate().toString())) {
            LocalDate birthDate = extractBirthDate(preview.getSourceId());
            if (birthDate != null) {
                singer.setBirthDate(birthDate);
            }
        }
    }

    private LocalDate extractBirthDate(String sourceId) {
        if (StrUtil.isBlank(sourceId)) {
            return null;
        }
        JSONObject artist = externalMusicApiClient.getMusicBrainzArtistDetail(sourceId);
        if (artist == null) {
            return null;
        }
        JSONObject lifeSpan = artist.getJSONObject("life-span");
        if (lifeSpan == null || StrUtil.isBlank(lifeSpan.getString("begin"))) {
            return null;
        }
        try {
            return LocalDate.parse(lifeSpan.getString("begin"));
        } catch (Exception ignore) {
            return null;
        }
    }

    private String extractMusicBrainzGenre(JSONObject artist) {
        JSONArray genres = artist.getJSONArray("genres");
        if (genres != null && !genres.isEmpty()) {
            return genres.getJSONObject(0).getString("name");
        }
        JSONArray tags = artist.getJSONArray("tags");
        if (tags != null && !tags.isEmpty()) {
            return tags.getJSONObject(0).getString("name");
        }
        return null;
    }

    private String buildAlbumsJson(JSONArray audioDbAlbums, JSONArray lastFmAlbums, JSONObject musicBrainzArtist) {
        List<Map<String, Object>> albums = new ArrayList<>();
        if (audioDbAlbums != null && !audioDbAlbums.isEmpty()) {
            for (int i = 0; i < audioDbAlbums.size() && albums.size() < 8; i++) {
                JSONObject item = audioDbAlbums.getJSONObject(i);
                Map<String, Object> album = new LinkedHashMap<>();
                album.put("name", item.getString("strAlbum"));
                album.put("year", item.getString("intYearReleased"));
                albums.add(album);
            }
        } else if (lastFmAlbums != null && !lastFmAlbums.isEmpty()) {
            for (int i = 0; i < lastFmAlbums.size() && albums.size() < 8; i++) {
                JSONObject item = lastFmAlbums.getJSONObject(i);
                Map<String, Object> album = new LinkedHashMap<>();
                album.put("name", item.getString("name"));
                album.put("year", extractLastFmAlbumYear(item));
                albums.add(album);
            }
        } else if (musicBrainzArtist != null) {
            JSONArray releaseGroups = musicBrainzArtist.getJSONArray("release-groups");
            if (releaseGroups != null) {
                for (int i = 0; i < releaseGroups.size() && albums.size() < 8; i++) {
                    JSONObject item = releaseGroups.getJSONObject(i);
                    Map<String, Object> album = new LinkedHashMap<>();
                    album.put("name", item.getString("title"));
                    String firstReleaseDate = item.getString("first-release-date");
                    album.put("year", firstReleaseDate != null && firstReleaseDate.length() >= 4
                            ? firstReleaseDate.substring(0, 4)
                            : "");
                    albums.add(album);
                }
            }
        }
        return albums.isEmpty() ? "[]" : JSON.toJSONString(albums);
    }

    private String buildSongsJson(JSONArray audioDbTracks, JSONArray lastFmTracks) {
        List<Map<String, Object>> songs = new ArrayList<>();
        if (audioDbTracks != null) {
            for (int i = 0; i < audioDbTracks.size() && songs.size() < 10; i++) {
                JSONObject item = audioDbTracks.getJSONObject(i);
                Map<String, Object> song = new LinkedHashMap<>();
                song.put("name", item.getString("strTrack"));
                song.put("album", item.getString("strAlbum"));
                songs.add(song);
            }
        }
        if (songs.isEmpty() && lastFmTracks != null) {
            for (int i = 0; i < lastFmTracks.size() && songs.size() < 10; i++) {
                JSONObject item = lastFmTracks.getJSONObject(i);
                Map<String, Object> song = new LinkedHashMap<>();
                song.put("name", item.getString("name"));
                JSONObject album = item.getJSONObject("album");
                song.put("album", album == null ? null : album.getString("title"));
                songs.add(song);
            }
        }
        return songs.isEmpty() ? "[]" : JSON.toJSONString(songs);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private SingerSyncPreviewVO buildEnrichmentPreview(Singer singer) {
        SingerSyncPreviewVO preview = buildPreview("SEED", null, singer.getName());
        if (hasEnrichmentData(singer, preview)) {
            preview.setName(singer.getName());
            return preview;
        }

        List<SingerSyncCandidateVO> candidates = searchCandidates(singer.getName(), 5);
        SingerSyncCandidateVO bestCandidate = pickBestCandidate(candidates, singer.getName());
        if (bestCandidate == null) {
            preview.setName(singer.getName());
            return preview;
        }

        SingerSyncPreviewVO candidatePreview = buildPreview(bestCandidate.getSource(), bestCandidate.getSourceId(), bestCandidate.getName());
        candidatePreview.setName(singer.getName());
        return candidatePreview;
    }

    private SingerSyncCandidateVO pickBestCandidate(List<SingerSyncCandidateVO> candidates, String singerName) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        for (SingerSyncCandidateVO candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            if (Objects.equals(StrUtil.trim(candidate.getName()), StrUtil.trim(singerName))) {
                return candidate;
            }
            if (candidate.getAliases() != null) {
                for (String alias : candidate.getAliases()) {
                    if (Objects.equals(StrUtil.trim(alias), StrUtil.trim(singerName))) {
                        return candidate;
                    }
                }
            }
        }
        return candidates.get(0);
    }

    private boolean hasWorkData(String jsonValue) {
        return StrUtil.isNotBlank(jsonValue) && !EMPTY_JSON_ARRAY.equals(jsonValue.trim());
    }

    private boolean hasEnrichmentData(Singer singer, SingerSyncPreviewVO preview) {
        boolean missingAvatar = isMissingImage(singer.getAvatar());
        boolean missingPhoto = isMissingImage(singer.getPhoto());
        boolean missingDescription = isPlaceholderDescription(singer);
        boolean missingAlbums = !hasWorkData(singer.getAlbums());
        boolean missingSongs = !hasWorkData(singer.getSongs());

        return (missingAvatar && StrUtil.isNotBlank(preview.getAvatar()))
                || (missingPhoto && StrUtil.isNotBlank(preview.getPhoto()))
                || (missingDescription && StrUtil.isNotBlank(preview.getDescription()))
                || (missingAlbums && hasWorkData(preview.getAlbums()))
                || (missingSongs && hasWorkData(preview.getSongs()));
    }

    private String buildEnrichMessage(SingerSyncPreviewVO preview) {
        int songCount = countJsonItems(preview.getSongs());
        int albumCount = countJsonItems(preview.getAlbums());
        List<String> updates = new ArrayList<>();
        if (StrUtil.isNotBlank(preview.getAvatar()) || StrUtil.isNotBlank(preview.getPhoto())) {
            updates.add("图片");
        }
        if (StrUtil.isNotBlank(preview.getDescription())) {
            updates.add("简介");
        }
        if (songCount > 0) {
            updates.add(songCount + " 首歌曲");
        }
        if (albumCount > 0) {
            updates.add(albumCount + " 张专辑");
        }
        return updates.isEmpty() ? "已尝试刷新资料" : "已补全 " + String.join("、", updates);
    }

    private int normalizeEnrichLimit(Integer limit) {
        return limit == null || limit <= 0 ? 100 : Math.min(limit, 500);
    }

    private List<Singer> findEnrichmentTargets(int safeLimit) {
        return singerMapper.selectList(
                new LambdaQueryWrapper<Singer>()
                        .eq(Singer::getStatus, 1)
                        .and(wrapper -> wrapper
                                .isNull(Singer::getSongs)
                                .or().eq(Singer::getSongs, EMPTY_JSON_ARRAY)
                                .or().isNull(Singer::getAlbums)
                                .or().eq(Singer::getAlbums, EMPTY_JSON_ARRAY)
                                .or().isNull(Singer::getAvatar)
                                .or().eq(Singer::getAvatar, "")
                                .or().eq(Singer::getAvatar, DEFAULT_SINGER_AVATAR)
                                .or().isNull(Singer::getPhoto)
                                .or().eq(Singer::getPhoto, "")
                                .or().eq(Singer::getPhoto, DEFAULT_SINGER_AVATAR))
                        .orderByAsc(Singer::getId)
                        .last("LIMIT " + safeLimit)
        );
    }

    private SingerBatchImportResultVO runEnrichBatch(List<Singer> targetSingers, EnrichTaskState taskState) {
        SingerBatchImportResultVO result = taskState == null
                ? createEnrichResult(targetSingers.size())
                : taskState.prepareResult(targetSingers.size());

        for (int index = 0; index < targetSingers.size(); index++) {
            Singer singer = targetSingers.get(index);
            int rowNumber = index + 1;
            if (taskState != null) {
                taskState.setCurrentSingerName(singer.getName());
            }

            try {
                SingerSyncPreviewVO preview = buildEnrichmentPreview(singer);
                if (!hasEnrichmentData(singer, preview)) {
                    recordEnrichOutcome(result, taskState, rowNumber, singer.getName(), "SKIPPED", "外部数据源未返回可用的图片、简介或作品信息");
                    continue;
                }

                applyEnrichmentPreview(singer, preview);
                singer.setName(singer.getName());
                singerMapper.updateById(singer);
                recordEnrichOutcome(result, taskState, rowNumber, singer.getName(), "UPDATED", buildEnrichMessage(preview));
            } catch (RuntimeException ex) {
                recordEnrichOutcome(result, taskState, rowNumber, singer.getName(), "FAILED", StrUtil.blankToDefault(ex.getMessage(), "补全作品失败"));
            }
        }

        return result;
    }

    private SingerBatchImportResultVO createEnrichResult(int totalRows) {
        SingerBatchImportResultVO result = new SingerBatchImportResultVO();
        result.setFileName(ENRICH_FILE_NAME);
        result.setMode(ENRICH_MODE);
        result.setTotalRows(totalRows);
        return result;
    }

    private void recordEnrichOutcome(SingerBatchImportResultVO result,
                                     EnrichTaskState taskState,
                                     int rowNumber,
                                     String singerName,
                                     String action,
                                     String message) {
        if (taskState != null) {
            taskState.recordRow(rowNumber, singerName, action, message);
            return;
        }

        switch (action) {
            case "UPDATED":
                result.setUpdatedCount(result.getUpdatedCount() + 1);
                break;
            case "SKIPPED":
                result.setSkippedCount(result.getSkippedCount() + 1);
                break;
            case "FAILED":
                result.setFailedCount(result.getFailedCount() + 1);
                break;
            default:
                break;
        }
        appendImportMessage(result, rowNumber, singerName, action, message);
    }

    private void executeEnrichTask(EnrichTaskState taskState) {
        try {
            List<Singer> targetSingers = findEnrichmentTargets(taskState.getLimit());
            taskState.markRunning();
            runEnrichBatch(targetSingers, taskState);
            if (targetSingers.isEmpty()) {
                taskState.markCompleted("当前没有需要补全的歌手");
            } else {
                taskState.markCompleted("资料补全完成");
            }
        } catch (Exception ex) {
            log.error("admin_enrich_task_failed taskId={}", taskState.getTaskId(), ex);
            taskState.markFailed(StrUtil.blankToDefault(ex.getMessage(), "资料补全任务执行失败"));
        } finally {
            activeEnrichTaskId.compareAndSet(taskState.getTaskId(), null);
        }
    }

    private EnrichTaskState getActiveEnrichTaskState() {
        String taskId = activeEnrichTaskId.get();
        if (StrUtil.isBlank(taskId)) {
            return null;
        }

        EnrichTaskState taskState = enrichTasks.get(taskId);
        if (taskState == null || !taskState.isActive()) {
            activeEnrichTaskId.compareAndSet(taskId, null);
            return null;
        }
        return taskState;
    }

    private int countJsonItems(String jsonValue) {
        if (!hasWorkData(jsonValue)) {
            return 0;
        }
        try {
            return JSON.parseArray(jsonValue).size();
        } catch (Exception ignore) {
            return 0;
        }
    }

    private Singer createSingerSkeleton() {
        Singer singer = new Singer();
        singer.setStatus(1);
        singer.setViewCount(0);
        singer.setFavoriteCount(0);
        singer.setAvatar(DEFAULT_SINGER_AVATAR);
        singer.setPhoto(DEFAULT_SINGER_AVATAR);
        singer.setAlbums(EMPTY_JSON_ARRAY);
        singer.setSongs(EMPTY_JSON_ARRAY);
        return singer;
    }

    private void applyEnrichmentPreview(Singer singer, SingerSyncPreviewVO preview) {
        if (isMissingImage(singer.getAvatar()) && StrUtil.isNotBlank(preview.getAvatar())) {
            singer.setAvatar(preview.getAvatar());
        }
        if (isMissingImage(singer.getPhoto()) && StrUtil.isNotBlank(preview.getPhoto())) {
            singer.setPhoto(preview.getPhoto());
        }
        if (StrUtil.isBlank(singer.getGenre()) && StrUtil.isNotBlank(preview.getGenre())) {
            singer.setGenre(preview.getGenre());
        }
        if (StrUtil.isBlank(singer.getCountry()) && StrUtil.isNotBlank(preview.getCountry())) {
            singer.setCountry(preview.getCountry());
        }
        if (isPlaceholderDescription(singer) && StrUtil.isNotBlank(preview.getDescription())) {
            singer.setDescription(preview.getDescription());
        }
        if (!hasWorkData(singer.getAlbums()) && hasWorkData(preview.getAlbums())) {
            singer.setAlbums(preview.getAlbums());
        }
        if (!hasWorkData(singer.getSongs()) && hasWorkData(preview.getSongs())) {
            singer.setSongs(preview.getSongs());
        }
        if (singer.getBirthDate() == null) {
            LocalDate birthDate = extractBirthDate(preview.getSourceId());
            if (birthDate != null) {
                singer.setBirthDate(birthDate);
            }
        }
    }

    private Singer findSingerByName(String singerName) {
        return singerMapper.selectOne(
                new LambdaQueryWrapper<Singer>()
                        .eq(Singer::getName, singerName)
                        .last("LIMIT 1")
        );
    }

    private void applyImportRow(Singer singer, Map<String, String> row, String singerName) {
        singer.setName(singerName);

        String avatar = lookupValue(row, "头像", "图片", "图片地址", "avatar", "image", "cover");
        String photo = lookupValue(row, "详情图", "photo", "大图");
        String genre = lookupValue(row, "流派", "genre", "标签");
        String country = lookupValue(row, "国家地区", "国家/地区", "国家", "地区", "country");
        String description = lookupValue(row, "简介", "description", "bio");
        String birthDate = lookupValue(row, "出生日期", "生日", "birthdate");
        String neteaseUrl = lookupValue(row, "网易云链接", "网易云地址", "neteaseurl");
        String albums = lookupValue(row, "专辑", "专辑列表", "albums");
        String songs = lookupValue(row, "热门歌曲", "代表作", "歌曲", "歌曲列表", "songs");

        if (StrUtil.isNotBlank(avatar)) {
            singer.setAvatar(avatar.trim());
            if (StrUtil.isBlank(photo)) {
                singer.setPhoto(avatar.trim());
            }
        }
        if (StrUtil.isNotBlank(photo)) {
            singer.setPhoto(photo.trim());
        }
        if (StrUtil.isNotBlank(genre)) {
            singer.setGenre(genre.trim());
        }
        if (StrUtil.isNotBlank(country)) {
            singer.setCountry(country.trim());
        }
        if (StrUtil.isNotBlank(description)) {
            singer.setDescription(description.trim());
        }
        if (StrUtil.isNotBlank(neteaseUrl)) {
            singer.setNeteaseUrl(neteaseUrl.trim());
        }

        LocalDate parsedDate = parseDate(birthDate);
        if (parsedDate != null) {
            singer.setBirthDate(parsedDate);
        }

        if (StrUtil.isNotBlank(albums)) {
            singer.setAlbums(normalizeAlbumsValue(albums));
        }
        if (StrUtil.isNotBlank(songs)) {
            singer.setSongs(normalizeSongsValue(songs));
        }

        if (StrUtil.isBlank(singer.getAvatar())) {
            singer.setAvatar(DEFAULT_SINGER_AVATAR);
        }
        if (StrUtil.isBlank(singer.getPhoto())) {
            singer.setPhoto(StrUtil.blankToDefault(singer.getAvatar(), DEFAULT_SINGER_AVATAR));
        }
        if (StrUtil.isBlank(singer.getDescription())) {
            singer.setDescription(buildDefaultDescription(singerName, singer.getCountry(), singer.getGenre()));
        }
        if (StrUtil.isBlank(singer.getAlbums())) {
            singer.setAlbums(EMPTY_JSON_ARRAY);
        }
        if (StrUtil.isBlank(singer.getSongs())) {
            singer.setSongs(EMPTY_JSON_ARRAY);
        }
    }

    private String buildDefaultDescription(String singerName, String country, String genre) {
        String resolvedCountry = StrUtil.blankToDefault(country, "多地区");
        String resolvedGenre = StrUtil.blankToDefault(genre, "流行");
        return singerName + "是一位" + resolvedCountry + "的" + resolvedGenre
                + "歌手，已作为平台基础种子数据导入，后续可通过在线同步补充简介、专辑与热门歌曲。";
    }

    private String normalizeImportMode(String mode) {
        String normalized = StrUtil.blankToDefault(mode, "UPSERT").trim().toUpperCase(Locale.ROOT);
        if (!Arrays.asList("CREATE", "UPDATE", "UPSERT").contains(normalized)) {
            throw new BusinessException(400, "导入模式仅支持 CREATE / UPDATE / UPSERT");
        }
        return normalized;
    }

    private void appendImportMessage(SingerBatchImportResultVO result,
                                     Integer rowNumber,
                                     String singerName,
                                     String action,
                                     String message) {
        SingerBatchImportMessageVO item = new SingerBatchImportMessageVO();
        item.setRowNumber(rowNumber);
        item.setSingerName(singerName);
        item.setAction(action);
        item.setMessage(message);
        result.getDetails().add(item);
    }

    private List<Map<String, String>> parseImportRows(MultipartFile file) {
        String originalFilename = StrUtil.blankToDefault(file.getOriginalFilename(), "");
        String lowerName = originalFilename.toLowerCase(Locale.ROOT);
        try {
            if (lowerName.endsWith(".csv")) {
                return parseCsvRows(file);
            }
            if (lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls")) {
                return parseExcelRows(file);
            }
        } catch (IOException ex) {
            throw new BusinessException(500, "文件解析失败");
        }
        throw new BusinessException(400, "仅支持 CSV、XLSX、XLS 文件");
    }

    private List<Map<String, String>> parseCsvRows(MultipartFile file) throws IOException {
        List<Map<String, String>> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return records;
            }

            List<String> headers = parseCsvLine(stripBom(headerLine)).stream()
                    .map(this::normalizeHeader)
                    .toList();
            String line;
            while ((line = reader.readLine()) != null) {
                if (StrUtil.isBlank(line)) {
                    continue;
                }
                List<String> values = parseCsvLine(line);
                records.add(buildRowMap(headers, values));
            }
        }
        return records;
    }

    private List<Map<String, String>> parseExcelRows(MultipartFile file) throws IOException {
        List<Map<String, String>> records = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                return records;
            }

            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            List<String> headers = new ArrayList<>();
            int maxCells = headerRow == null ? 0 : headerRow.getLastCellNum();
            for (int index = 0; index < maxCells; index++) {
                headers.add(normalizeHeader(formatter.formatCellValue(headerRow.getCell(index))));
            }

            for (int rowIndex = sheet.getFirstRowNum() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                List<String> values = new ArrayList<>();
                boolean hasContent = false;
                for (int cellIndex = 0; cellIndex < maxCells; cellIndex++) {
                    Cell cell = row.getCell(cellIndex);
                    String cellValue = formatter.formatCellValue(cell);
                    if (StrUtil.isNotBlank(cellValue)) {
                        hasContent = true;
                    }
                    values.add(cellValue);
                }
                if (!hasContent) {
                    continue;
                }

                records.add(buildRowMap(headers, values));
            }
        } catch (Exception ex) {
            throw new BusinessException(400, "Excel 文件解析失败");
        }
        return records;
    }

    private Map<String, String> buildRowMap(List<String> headers, List<String> values) {
        Map<String, String> row = new LinkedHashMap<>();
        for (int index = 0; index < headers.size(); index++) {
            String header = index < headers.size() ? headers.get(index) : "";
            if (StrUtil.isBlank(header)) {
                continue;
            }
            String value = index < values.size() ? values.get(index) : "";
            row.put(header, StrUtil.nullToEmpty(value).trim());
        }
        return row;
    }

    private String lookupValue(Map<String, String> row, String... aliases) {
        for (String alias : aliases) {
            String value = row.get(normalizeHeader(alias));
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private String normalizeHeader(String header) {
        return StrUtil.nullToEmpty(header)
                .trim()
                .replace("：", "")
                .replace(":", "")
                .replace("/", "")
                .replace("-", "")
                .replace("_", "")
                .replace(" ", "")
                .toLowerCase(Locale.ROOT);
    }

    private String stripBom(String text) {
        if (text != null && !text.isEmpty() && text.charAt(0) == '\uFEFF') {
            return text.substring(1);
        }
        return text;
    }

    private List<String> parseCsvLine(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char ch = line.charAt(index);
            if (ch == '"') {
                if (inQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    current.append('"');
                    index++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                cells.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        cells.add(current.toString().trim());
        return cells;
    }

    private LocalDate parseDate(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }

        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("yyyy/M/d"),
                DateTimeFormatter.ofPattern("yyyy.M.d")
        );
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(value.trim(), formatter);
            } catch (Exception ignore) {
                // try next formatter
            }
        }
        return null;
    }

    private String normalizeAlbumsValue(String value) {
        String trimmed = value.trim();
        if (trimmed.startsWith("[")) {
            return trimmed;
        }

        List<Map<String, Object>> albums = new ArrayList<>();
        for (String item : trimmed.split("[|；;、]")) {
            if (StrUtil.isBlank(item)) {
                continue;
            }
            Map<String, Object> album = new LinkedHashMap<>();
            album.put("name", item.trim());
            albums.add(album);
        }
        return albums.isEmpty() ? "[]" : JSON.toJSONString(albums);
    }

    private String normalizeSongsValue(String value) {
        String trimmed = value.trim();
        if (trimmed.startsWith("[")) {
            return trimmed;
        }

        List<Map<String, Object>> songs = new ArrayList<>();
        for (String item : trimmed.split("[|；;、]")) {
            if (StrUtil.isBlank(item)) {
                continue;
            }
            Map<String, Object> song = new LinkedHashMap<>();
            String[] parts = item.split("@", 2);
            song.put("name", parts[0].trim());
            if (parts.length > 1 && StrUtil.isNotBlank(parts[1])) {
                song.put("album", parts[1].trim());
            }
            songs.add(song);
        }
        return songs.isEmpty() ? "[]" : JSON.toJSONString(songs);
    }

    private String extractLastFmImage(JSONObject artist) {
        if (artist == null) {
            return null;
        }
        JSONArray images = artist.getJSONArray("image");
        if (images == null || images.isEmpty()) {
            return null;
        }

        List<String> preferredSizes = List.of("mega", "extralarge", "large", "medium", "small");
        for (String preferredSize : preferredSizes) {
            for (int i = 0; i < images.size(); i++) {
                JSONObject image = images.getJSONObject(i);
                if (preferredSize.equalsIgnoreCase(image.getString("size"))) {
                    String value = image.getString("#text");
                    if (StrUtil.isNotBlank(value)) {
                        return value;
                    }
                }
            }
        }

        for (int i = 0; i < images.size(); i++) {
            String value = images.getJSONObject(i).getString("#text");
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private String extractLastFmTag(JSONObject artist) {
        if (artist == null) {
            return null;
        }
        JSONObject tags = artist.getJSONObject("tags");
        if (tags == null) {
            return null;
        }
        JSONArray tagArray = tags.getJSONArray("tag");
        if (tagArray != null && !tagArray.isEmpty()) {
            return tagArray.getJSONObject(0).getString("name");
        }
        return null;
    }

    private String extractLastFmBio(JSONObject artist) {
        if (artist == null) {
            return null;
        }
        JSONObject bio = artist.getJSONObject("bio");
        if (bio == null) {
            return null;
        }
        String rawValue = firstNonBlank(bio.getString("summary"), bio.getString("content"));
        if (StrUtil.isBlank(rawValue)) {
            return null;
        }

        String cleaned = rawValue
                .replaceAll("<[^>]+>", " ")
                .replace("Read more on Last.fm", " ")
                .replace("&quot;", "\"")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replaceAll("\\s+", " ")
                .trim();
        return StrUtil.emptyToNull(cleaned);
    }

    private String extractLastFmAlbumYear(JSONObject album) {
        if (album == null) {
            return "";
        }
        JSONObject wiki = album.getJSONObject("wiki");
        String published = wiki == null ? null : wiki.getString("published");
        if (StrUtil.isNotBlank(published)) {
            String normalized = published.replaceAll(".*?(\\d{4}).*", "$1");
            if (normalized.matches("\\d{4}")) {
                return normalized;
            }
        }
        return "";
    }

    private boolean isMissingImage(String imageUrl) {
        return StrUtil.isBlank(imageUrl) || DEFAULT_SINGER_AVATAR.equals(imageUrl.trim());
    }

    private boolean isPlaceholderDescription(Singer singer) {
        return StrUtil.isBlank(singer.getDescription()) || singer.getDescription().contains("已作为平台基础种子数据导入");
    }

    private static SingerBatchImportResultVO copyResult(SingerBatchImportResultVO source) {
        SingerBatchImportResultVO copy = new SingerBatchImportResultVO();
        if (source == null) {
            return copy;
        }

        copy.setFileName(source.getFileName());
        copy.setMode(source.getMode());
        copy.setTotalRows(source.getTotalRows());
        copy.setImportedCount(source.getImportedCount());
        copy.setUpdatedCount(source.getUpdatedCount());
        copy.setSkippedCount(source.getSkippedCount());
        copy.setFailedCount(source.getFailedCount());

        List<SingerBatchImportMessageVO> details = new ArrayList<>();
        for (SingerBatchImportMessageVO item : source.getDetails()) {
            SingerBatchImportMessageVO cloned = new SingerBatchImportMessageVO();
            cloned.setRowNumber(item.getRowNumber());
            cloned.setSingerName(item.getSingerName());
            cloned.setAction(item.getAction());
            cloned.setMessage(item.getMessage());
            details.add(cloned);
        }
        copy.setDetails(details);
        return copy;
    }

    private static final class EnrichTaskState {

        private final String taskId;
        private final Integer limit;
        private final SingerBatchImportResultVO result = new SingerBatchImportResultVO();

        private String status = TASK_PENDING;
        private String message = "资料补全任务已创建";
        private Integer totalRows = 0;
        private Integer processedRows = 0;
        private String currentSingerName;
        private LocalDateTime startTime;
        private LocalDateTime endTime;

        private EnrichTaskState(String taskId, Integer limit) {
            this.taskId = taskId;
            this.limit = limit;
            this.result.setFileName(ENRICH_FILE_NAME);
            this.result.setMode(ENRICH_MODE);
        }

        private String getTaskId() {
            return taskId;
        }

        private Integer getLimit() {
            return limit;
        }

        private synchronized SingerBatchImportResultVO prepareResult(int totalRows) {
            this.startTime = LocalDateTime.now();
            this.status = TASK_RUNNING;
            this.message = "资料补全任务执行中";
            this.totalRows = totalRows;
            this.processedRows = 0;
            this.currentSingerName = null;
            this.endTime = null;
            this.result.setTotalRows(totalRows);
            this.result.setImportedCount(0);
            this.result.setUpdatedCount(0);
            this.result.setSkippedCount(0);
            this.result.setFailedCount(0);
            this.result.getDetails().clear();
            return this.result;
        }

        private synchronized void markRunning() {
            this.status = TASK_RUNNING;
            this.message = "资料补全任务执行中";
            if (this.startTime == null) {
                this.startTime = LocalDateTime.now();
            }
        }

        private synchronized void setCurrentSingerName(String currentSingerName) {
            this.currentSingerName = currentSingerName;
        }

        private synchronized void recordRow(int rowNumber, String singerName, String action, String message) {
            SingerBatchImportMessageVO item = new SingerBatchImportMessageVO();
            item.setRowNumber(rowNumber);
            item.setSingerName(singerName);
            item.setAction(action);
            item.setMessage(message);
            this.result.getDetails().add(item);

            switch (action) {
                case "UPDATED":
                    this.result.setUpdatedCount(this.result.getUpdatedCount() + 1);
                    break;
                case "SKIPPED":
                    this.result.setSkippedCount(this.result.getSkippedCount() + 1);
                    break;
                case "FAILED":
                    this.result.setFailedCount(this.result.getFailedCount() + 1);
                    break;
                default:
                    break;
            }

            this.processedRows = this.processedRows + 1;
            this.currentSingerName = singerName;
            this.message = "正在补全 " + singerName;
        }

        private synchronized void markCompleted(String message) {
            this.status = TASK_COMPLETED;
            this.message = message;
            this.currentSingerName = null;
            this.endTime = LocalDateTime.now();
        }

        private synchronized void markFailed(String message) {
            this.status = TASK_FAILED;
            this.message = message;
            this.currentSingerName = null;
            this.endTime = LocalDateTime.now();
        }

        private synchronized boolean isActive() {
            return TASK_PENDING.equals(this.status) || TASK_RUNNING.equals(this.status);
        }

        private synchronized SingerEnrichTaskVO snapshot() {
            SingerEnrichTaskVO snapshot = new SingerEnrichTaskVO();
            snapshot.setTaskId(this.taskId);
            snapshot.setStatus(this.status);
            snapshot.setMessage(this.message);
            snapshot.setLimit(this.limit);
            snapshot.setTotalRows(this.totalRows);
            snapshot.setProcessedRows(this.processedRows);
            snapshot.setCurrentSingerName(this.currentSingerName);
            snapshot.setStartTime(this.startTime);
            snapshot.setEndTime(this.endTime);
            snapshot.setResult(copyResult(this.result));
            return snapshot;
        }
    }
}
