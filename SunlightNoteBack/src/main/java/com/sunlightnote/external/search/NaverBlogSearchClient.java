package com.sunlightnote.external.search;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class NaverBlogSearchClient {
    private final RestTemplate restTemplate;
    private final String apiClientId;
    private final String apiClientSecret;
    private final String baseUrl;

    public NaverBlogSearchClient(RestTemplate restTemplate,
            @Value("${naver.api.client-id}") String apiClientId,
            @Value("${naver.api.client-secret}") String apiClientSecret,
            @Value("${naver.blog.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.apiClientId = apiClientId;
        this.apiClientSecret = apiClientSecret;
        this.baseUrl = baseUrl;
    }

    public NaverBlogSearchResponse searchBlog(String query, int size) {
        URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("query", query)
                .queryParam("display", size)
                .queryParam("start", 1)
                .queryParam("sort", "sim")
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("X-Naver-Client-Id", apiClientId);
        headers.add("X-Naver-Client-Secret", apiClientSecret);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(uri, HttpMethod.GET, entity, NaverBlogSearchResponse.class).getBody();
    }

}
