package com.sunlightnote.external.youtube;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class YoutubeClient {

    private static final Logger logger = LoggerFactory.getLogger(YoutubeClient.class);

    @Value("${youtube.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public YoutubeClient() {
        this.restTemplate = new RestTemplate();
    }

    public List<YoutubeVideoDto> searchVideos(String query) {
        List<YoutubeVideoDto> videos = new ArrayList<>();
        try {

            String baseUrl = "https://www.googleapis.com/youtube/v3/search";
            String urlTemplate = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .queryParam("part", "{part}")
                    .queryParam("q", "{q}")
                    .queryParam("type", "{type}")
                    .queryParam("videoDuration", "{videoDuration}")
                    .queryParam("maxResults", "{maxResults}")
                    .queryParam("regionCode", "{regionCode}")
                    .queryParam("relevanceLanguage", "{relevanceLanguage}")
                    .queryParam("key", "{key}")
                    .encode()
                    .toUriString();

            Map<String, Object> uriVariables = new HashMap<>();
            uriVariables.put("part", "snippet");
            uriVariables.put("q", query);
            uriVariables.put("type", "video");
            uriVariables.put("videoDuration", "medium");
            uriVariables.put("maxResults", 5);
            uriVariables.put("regionCode", "KR");
            uriVariables.put("relevanceLanguage", "ko");
            uriVariables.put("key", apiKey);

            logger.info("[YouTube 검색 요청] query: {}", query);
            logger.info("[YouTube 실제 요청 URL 템플릿] {}", urlTemplate);

            ResponseEntity<String> response = restTemplate.getForEntity(urlTemplate, String.class, uriVariables);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject jsonResponse = new JSONObject(response.getBody());
                JSONArray items = jsonResponse.optJSONArray("items");

                if (items != null) {
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);
                        JSONObject id = item.optJSONObject("id");
                        JSONObject snippet = item.optJSONObject("snippet");

                        if (id != null && snippet != null && "youtube#video".equals(id.optString("kind"))) {
                            String videoId = id.optString("videoId");
                            String title = snippet.optString("title");
                            String channelTitle = snippet.optString("channelTitle");
                            String description = snippet.optString("description");
                            String publishedAt = snippet.optString("publishedAt");

                            JSONObject thumbnails = snippet.optJSONObject("thumbnails");
                            String thumbnailUrl = "";
                            if (thumbnails != null) {
                                JSONObject high = thumbnails.optJSONObject("high");
                                if (high != null) {
                                    thumbnailUrl = high.optString("url");
                                } else {
                                    JSONObject medium = thumbnails.optJSONObject("medium");
                                    thumbnailUrl = (medium != null) ? medium.optString("url") : "";
                                }
                            }

                            String duration = "medium";

                            videos.add(YoutubeVideoDto.builder()
                                    .videoId(videoId)
                                    .title(title)
                                    .channelTitle(channelTitle)
                                    .description(description)
                                    .thumbnailUrl(thumbnailUrl)
                                    .publishTime(publishedAt)
                                    .duration(duration)
                                    .build());
                        }
                    }
                }
                logger.info("[YouTube 검색 성공] 결과 수: {}", videos.size());
            } else {
                logger.error("[YouTube 검색 실패] StatusCode: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("[YouTube 검색 중 예외 발생]", e);
        }
        return videos;
    }
}
