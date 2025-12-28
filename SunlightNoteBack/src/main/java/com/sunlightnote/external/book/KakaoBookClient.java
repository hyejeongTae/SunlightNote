package com.sunlightnote.external.book;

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
public class KakaoBookClient {
    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String baseUrl;

    public KakaoBookClient(RestTemplate restTemplate,
            @Value("${kakao.api.key}") String apiKey,
            @Value("${kakao.book.base-url:https://dapi.kakao.com/v3/search/book}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    public KakaoBookResponse searchBooks(String query, int size) {
        URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("query", query)
                .queryParam("sort", "recency") // 최신순 정렬
                .queryParam("size", size)
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("Authorization", "KakaoAK " + apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<KakaoBookResponse> response = restTemplate.exchange(uri, HttpMethod.GET, entity,
                    KakaoBookResponse.class);

            return response.getBody();
        } catch (RestClientException e) {
            // 필요 시 로깅 후 null 또는 예외 전환
            return null;
        }
    }
}
