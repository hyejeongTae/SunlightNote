package com.sunlightnote.external.search;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NaverBlogSearchRequest {
    private String query; // 검색 키워드
    private Integer display; // 결과 개수
    private Integer start; // 시작 위치
    private String sort; // 정렬 방식

    public NaverBlogSearchRequest(String query, Integer display, Integer start, String sort) {
        this.query = query;
        this.display = display;
        this.start = start;
        this.sort = sort;
    }

    public NaverBlogSearchRequest() {
    }

}
