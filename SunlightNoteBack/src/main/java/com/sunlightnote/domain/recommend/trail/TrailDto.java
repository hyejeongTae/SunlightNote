package com.sunlightnote.domain.recommend.trail;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrailDto {

    private Long id;
    private String name;
    private String region;
    private String address; // 전체 주소
    private Double latitude; // 위도
    private Double longitude; // 경도
    private Double score; // 스코어링 점수
    private String highlight;

    public TrailDto() {
    }

    public TrailDto(Long id, String name, String region, String address,
            Double latitude, Double longitude,
            Double score, String highlight) {
        this.id = id;
        this.name = name;
        this.region = region;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.score = score;
        this.highlight = highlight;
    }
}
