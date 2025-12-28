package com.sunlightnote.domain.recommend.book;

import java.util.List;

public class AiBookKeywordResponseDto {
    private List<String> keywords;
    private String query;

    public AiBookKeywordResponseDto() {
    }

    public AiBookKeywordResponseDto(List<String> keywords, String query) {
        this.keywords = keywords;
        this.query = query;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
