package com.sunlightnote.external.local;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class LocalClient {
    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String baseUrl;

    public LocalClient(RestTemplate restTemplate,
            @Value("${kakao.api.key}") String apiKey,
            @Value("${kakao.local.base-url:https://dapi.kakao.com/v2/local/search/keyword.json}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    /**
     * Kakao Local API를 사용하여 키워드로 장소를 검색합니다.
     * 
     * @param request 검색 요청 정보 (위도, 경도, 반경, 키워드 등)
     * @return LocalResponse 검색 결과
     */
    public LocalResponse searchPlaces(LocalRequest request) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("query", request.getQuery());

        // 좌표가 있으면 추가
        if (request.getY() != null) {
            builder.queryParam("y", request.getY());
        }
        if (request.getX() != null) {
            builder.queryParam("x", request.getX());
        }

        // 반경이 있으면 추가 (최대 20000m)
        if (request.getRadius() != null) {
            builder.queryParam("radius", Math.min(request.getRadius(), 20000));
        }

        // 페이지와 사이즈
        if (request.getPage() != null) {
            builder.queryParam("page", request.getPage());
        }
        if (request.getSize() != null) {
            builder.queryParam("size", Math.min(request.getSize(), 15)); // 최대 15
        }

        // 카테고리 그룹 코드 (예: AT4-관광명소)
        if (request.getCategoryGroupCode() != null && !request.getCategoryGroupCode().isEmpty()) {
            builder.queryParam("category_group_code", request.getCategoryGroupCode());
        }

        // 정렬 방식 (distance 또는 accuracy)
        if (request.getSort() != null && !request.getSort().isEmpty()) {
            builder.queryParam("sort", request.getSort());
        }

        URI uri = builder.build()
                .encode(StandardCharsets.UTF_8)
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("Authorization", "KakaoAK " + apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<LocalResponse> response = restTemplate.exchange(
                    uri, HttpMethod.GET, entity, LocalResponse.class);
            return response.getBody();
        } catch (RestClientException e) {
            // 로깅 후 null 또는 예외 처리
            e.printStackTrace();
            return null;
        }
    }
}