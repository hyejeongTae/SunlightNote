package com.sunlightnote.external.local;

public class LocalRequest {
    private Double y; // 위도 (latitude)
    private Double x; // 경도 (longitude)
    private Integer radius; // 검색 반경 (미터 단위, 최대 20000)
    private String query; // 검색 키워드 (예: "공원", "산책로")
    private Integer page; // 결과 페이지 번호 (기본값: 1)
    private Integer size; // 한 페이지에 보여질 문서 개수 (기본값: 15, 최대 15)
    private String categoryGroupCode; // 카테고리 그룹 코드 (예: AT4-관광명소, CT1-문화시설, PK6-주차장)
    private String sort; // 정렬 방식 (distance: 거리순, accuracy: 정확도순)

    // 생성자
    public LocalRequest() {
    }

    public LocalRequest(Double y, Double x, Integer radius, String query) {
        this.y = y;
        this.x = x;
        this.radius = radius;
        this.query = query;
        this.page = 1;
        this.size = 15;
        this.sort = "distance"; // 기본값: 거리순
    }

    // Getter & Setter
    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Integer getRadius() {
        return radius;
    }

    public void setRadius(Integer radius) {
        this.radius = radius;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public String getCategoryGroupCode() {
        return categoryGroupCode;
    }

    public void setCategoryGroupCode(String categoryGroupCode) {
        this.categoryGroupCode = categoryGroupCode;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }
}