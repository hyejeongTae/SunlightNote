package com.sunlightnote.external.local;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LocalResponse {
    private Meta meta;
    private List<Document> documents;

    // Getter & Setter
    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    // 내부 클래스: Meta
    public static class Meta {
        @JsonProperty("same_name")
        private SameName sameName;

        @JsonProperty("pageable_count")
        private Integer pageableCount;

        @JsonProperty("total_count")
        private Integer totalCount;

        @JsonProperty("is_end")
        private Boolean isEnd;

        // Getter & Setter
        public SameName getSameName() {
            return sameName;
        }

        public void setSameName(SameName sameName) {
            this.sameName = sameName;
        }

        public Integer getPageableCount() {
            return pageableCount;
        }

        public void setPageableCount(Integer pageableCount) {
            this.pageableCount = pageableCount;
        }

        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Boolean getIsEnd() {
            return isEnd;
        }

        public void setIsEnd(Boolean isEnd) {
            this.isEnd = isEnd;
        }
    }

    // 내부 클래스: SameName
    public static class SameName {
        private List<String> region;
        private String keyword;
        @JsonProperty("selected_region")
        private String selectedRegion;

        // Getter & Setter
        public List<String> getRegion() {
            return region;
        }

        public void setRegion(List<String> region) {
            this.region = region;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getSelectedRegion() {
            return selectedRegion;
        }

        public void setSelectedRegion(String selectedRegion) {
            this.selectedRegion = selectedRegion;
        }
    }

    // 내부 클래스: Document (검색 결과)
    public static class Document {
        @JsonProperty("place_name")
        private String placeName;

        private String distance;

        @JsonProperty("place_url")
        private String placeUrl;

        @JsonProperty("category_name")
        private String categoryName;

        @JsonProperty("address_name")
        private String addressName;

        @JsonProperty("road_address_name")
        private String roadAddressName;

        private String id;
        private String phone;

        @JsonProperty("category_group_code")
        private String categoryGroupCode;

        @JsonProperty("category_group_name")
        private String categoryGroupName;

        private String x; // 경도
        private String y; // 위도

        // Getter & Setter
        public String getPlaceName() {
            return placeName;
        }

        public void setPlaceName(String placeName) {
            this.placeName = placeName;
        }

        public String getDistance() {
            return distance;
        }

        public void setDistance(String distance) {
            this.distance = distance;
        }

        public String getPlaceUrl() {
            return placeUrl;
        }

        public void setPlaceUrl(String placeUrl) {
            this.placeUrl = placeUrl;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public String getAddressName() {
            return addressName;
        }

        public void setAddressName(String addressName) {
            this.addressName = addressName;
        }

        public String getRoadAddressName() {
            return roadAddressName;
        }

        public void setRoadAddressName(String roadAddressName) {
            this.roadAddressName = roadAddressName;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getCategoryGroupCode() {
            return categoryGroupCode;
        }

        public void setCategoryGroupCode(String categoryGroupCode) {
            this.categoryGroupCode = categoryGroupCode;
        }

        public String getCategoryGroupName() {
            return categoryGroupName;
        }

        public void setCategoryGroupName(String categoryGroupName) {
            this.categoryGroupName = categoryGroupName;
        }

        public String getX() {
            return x;
        }

        public void setX(String x) {
            this.x = x;
        }

        public String getY() {
            return y;
        }

        public void setY(String y) {
            this.y = y;
        }
    }
}