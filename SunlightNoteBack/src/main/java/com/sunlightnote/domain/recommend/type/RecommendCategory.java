package com.sunlightnote.domain.recommend.type;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RecommendCategory {

    BOOK("BOOK"), // 잠(바람) → 책 추천
    CAFE("CAFE"), // 물(물) → 카페 추천
    TRAIL("TRAIL"), // 산책(풀) → 산책로 추천
    RECIPE("RECIPE"); // 식단(흙) → 레시피 추천

    private final String value;

    RecommendCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static RecommendCategory fromValue(String value) {
        for (RecommendCategory category : RecommendCategory.values()) {
            if (category.value.equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown RecommendCategory: " + value);
    }
}