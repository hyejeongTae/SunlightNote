package com.sunlightnote.domain.recommend.cafe;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CafeDto {

    private Long id;
    private String name; // 카페명
    private String region; // 지역
    private String address; // 정확한 주소
    private String signatureMenu; // 대표메뉴
    private String highlight; // 주요 특징 및 설명
    private String url; // 카페 URL

    private Double latitude; // 위도
    private Double longitude; // 경도
    private Double score; // 스코어링 점수

    public CafeDto() {
    }

    public CafeDto(Long id, String name, String region, String address, String signatureMenu, String highlight,
            String url,
            Double latitude, Double longitude, Double score) {
        this.id = id;
        this.name = name;
        this.region = region;
        this.address = address;
        this.signatureMenu = signatureMenu;
        this.highlight = highlight;
        this.url = url;

        this.latitude = latitude;
        this.longitude = longitude;
        this.score = score;
    }
}
