package com.sunlightnote.external.book;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KakaoBookDocument {

    private String title; // 도서 제목
    private String contents; // 소개/줄거리(짧은 요약)
    private List<String> authors; // 저자 리스트
    private String publisher; // 출판사
    private String thumbnail; // 표지 이미지 URL
    private String url; // Kakao 책 상세 페이지 URL

    public KakaoBookDocument() {
    }

    public KakaoBookDocument(String title, String contents, List<String> authors, String publisher, String thumbnail,
            String url) {
        this.title = title;
        this.contents = contents;
        this.authors = authors;
        this.publisher = publisher;
        this.thumbnail = thumbnail;
        this.url = url;
    }

}