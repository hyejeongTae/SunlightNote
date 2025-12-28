package com.sunlightnote.domain.recommend.type;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CharacterType {
    wind("wind"), // 책
    water("water"), // 카페
    grass("grass"), // 산책로
    earth("earth"); // 레시피

    private final String value;

    CharacterType(String value) {
        this.value = value;
    }

    @JsonValue // Java -> JSON으로 만들 때 어떻게 보낼지 지정
    public String getValue() {
        return value;
    }

    @JsonCreator // JSON → Java 변환 시 어떤 방식으로 객체를 만들지 정의
    public static CharacterType fromValue(String value) {
        for (CharacterType type : CharacterType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid CharacterType: " + value);
    }
}
