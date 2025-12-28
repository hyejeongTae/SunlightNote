package com.sunlightnote.domain.recommend;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.domain.recommend.type.RecommendCategory;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecommendModel {

    private Long id;
    private Long userId;
    private Long dailyLogId;
    private LocalDate date;

    private CharacterType characterType;
    private RecommendCategory category;

    private String payloadJson; // RecommendResponseDto를 JSON으로 직렬화하여 저장

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
