package com.singer.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.singer.vo.SingerSyncCandidateVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class ExternalMusicApiClient {

    private static final String MUSIC_BRAINZ_BASE = "https://musicbrainz.org/ws/2";
    private static final String AUDIO_DB_BASE = "https://www.theaudiodb.com/api/v1/json/2";
    private static final String LAST_FM_BASE = "https://ws.audioscrobbler.com/2.0/";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    @Value("${external.lastfm.api-key:}")
    private String lastFmApiKey;

    public List<SingerSyncCandidateVO> searchArtists(String keyword, Integer limit) {
        int safeLimit = limit == null || limit <= 0 ? 8 : Math.min(limit, 15);
        String encoded = encode(keyword);
        String url = MUSIC_BRAINZ_BASE + "/artist?fmt=json&limit=" + safeLimit + "&query=" + encoded;
        JSONObject root = getJson(url);
        JSONArray artists = root == null ? null : root.getJSONArray("artists");
        if (artists == null) {
            return List.of();
        }

        List<SingerSyncCandidateVO> result = new ArrayList<>();
        for (int i = 0; i < artists.size(); i++) {
            JSONObject item = artists.getJSONObject(i);
            SingerSyncCandidateVO vo = new SingerSyncCandidateVO();
            vo.setSource("MUSICBRAINZ");
            vo.setSourceId(item.getString("id"));
            vo.setName(item.getString("name"));
            vo.setCountry(item.getString("country"));
            vo.setGenre(extractGenre(item));
            vo.setDescription(item.getString("disambiguation"));
            vo.setAliases(extractAliases(item.getJSONArray("aliases")));
            result.add(vo);
        }
        return result;
    }

    public JSONObject getMusicBrainzArtistDetail(String sourceId) {
        String url = MUSIC_BRAINZ_BASE + "/artist/" + sourceId + "?fmt=json&inc=aliases+genres+release-groups";
        return getJson(url);
    }

    public JSONObject getAudioDbArtistByName(String artistName) {
        if (artistName == null || artistName.isBlank()) {
            return null;
        }
        String encoded = encode(artistName);
        JSONObject root = getJson(AUDIO_DB_BASE + "/search.php?s=" + encoded);
        JSONArray artists = root == null ? null : root.getJSONArray("artists");
        if (artists == null || artists.isEmpty()) {
            return null;
        }
        return artists.getJSONObject(0);
    }

    public JSONArray getAudioDbTopTracks(String artistName) {
        if (artistName == null || artistName.isBlank()) {
            return new JSONArray();
        }
        String encoded = encode(artistName);
        JSONObject root = getJson(AUDIO_DB_BASE + "/track-top10.php?s=" + encoded);
        JSONArray tracks = root == null ? null : root.getJSONArray("track");
        return tracks == null ? new JSONArray() : tracks;
    }

    public JSONArray getAudioDbAlbums(String artistName) {
        if (artistName == null || artistName.isBlank()) {
            return new JSONArray();
        }
        String encoded = encode(artistName);
        JSONObject root = getJson(AUDIO_DB_BASE + "/discography.php?s=" + encoded);
        JSONArray albums = root == null ? null : root.getJSONArray("album");
        return albums == null ? new JSONArray() : albums;
    }

    public JSONObject getLastFmArtistInfo(String artistName, String mbid) {
        JSONObject root = getLastFmRoot("artist.getInfo", artistName, mbid, null);
        return root == null ? null : root.getJSONObject("artist");
    }

    public JSONArray getLastFmTopAlbums(String artistName, String mbid, Integer limit) {
        JSONObject root = getLastFmRoot("artist.getTopAlbums", artistName, mbid, limit);
        JSONObject topAlbums = root == null ? null : root.getJSONObject("topalbums");
        return toJsonArray(topAlbums == null ? null : topAlbums.get("album"));
    }

    public JSONArray getLastFmTopTracks(String artistName, String mbid, Integer limit) {
        JSONObject root = getLastFmRoot("artist.getTopTracks", artistName, mbid, limit);
        JSONObject topTracks = root == null ? null : root.getJSONObject("toptracks");
        return toJsonArray(topTracks == null ? null : topTracks.get("track"));
    }

    private JSONObject getLastFmRoot(String method, String artistName, String mbid, Integer limit) {
        if (lastFmApiKey == null || lastFmApiKey.isBlank()) {
            return null;
        }
        if ((artistName == null || artistName.isBlank()) && (mbid == null || mbid.isBlank())) {
            return null;
        }

        StringBuilder url = new StringBuilder(LAST_FM_BASE)
                .append("?method=").append(encode(method))
                .append("&api_key=").append(encode(lastFmApiKey.trim()))
                .append("&format=json")
                .append("&autocorrect=1");
        if (limit != null && limit > 0) {
            url.append("&limit=").append(limit);
        }
        if (mbid != null && !mbid.isBlank()) {
            url.append("&mbid=").append(encode(mbid.trim()));
        } else {
            url.append("&artist=").append(encode(artistName.trim()));
        }

        JSONObject root = getJson(url.toString());
        if (root == null || root.getInteger("error") != null) {
            return null;
        }
        return root;
    }

    private JSONObject getJson(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .GET()
                    .header("Accept", "application/json")
                    .header("User-Agent", "SingerRecommendSystem/1.0 (study project)")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300 || response.body() == null || response.body().isBlank()) {
                return null;
            }
            return JSON.parseObject(response.body());
        } catch (Exception ex) {
            log.warn("Failed to fetch external music data from {}: {}", url, ex.getMessage());
            return null;
        }
    }

    private String extractGenre(JSONObject item) {
        JSONArray genres = item.getJSONArray("genres");
        if (genres != null && !genres.isEmpty()) {
            return genres.getJSONObject(0).getString("name");
        }
        JSONArray tags = item.getJSONArray("tags");
        if (tags != null && !tags.isEmpty()) {
            return tags.getJSONObject(0).getString("name");
        }
        return null;
    }

    private List<String> extractAliases(JSONArray aliases) {
        if (aliases == null || aliases.isEmpty()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < aliases.size() && result.size() < 5; i++) {
            String name = aliases.getJSONObject(i).getString("name");
            if (name != null && !name.isBlank()) {
                result.add(name);
            }
        }
        return result;
    }

    private JSONArray toJsonArray(Object rawValue) {
        if (rawValue instanceof JSONArray) {
            return (JSONArray) rawValue;
        }
        if (rawValue instanceof JSONObject) {
            JSONArray array = new JSONArray();
            array.add(rawValue);
            return array;
        }
        return new JSONArray();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
