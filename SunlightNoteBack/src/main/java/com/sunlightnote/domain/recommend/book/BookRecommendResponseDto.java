package com.sunlightnote.domain.recommend.book;

import java.time.LocalDate;
import java.util.List;

import com.sunlightnote.domain.recommend.RecommendResponseDto;
import com.sunlightnote.domain.recommend.type.RecommendCategory;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookRecommendResponseDto {
    private Long dailyLogId;
    private RecommendCategory category;
    private LocalDate date;
    private List<RecommendResponseDto> books;

    public BookRecommendResponseDto() {
    }

    public BookRecommendResponseDto(Long dailyLogId,
            RecommendCategory category,
            LocalDate date,
            List<RecommendResponseDto> books) {
        this.dailyLogId = dailyLogId;
        this.category = category;
        this.date = date;
        this.books = books;
    }
}
