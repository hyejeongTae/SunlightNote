package com.sunlightnote.domain.recommend.book;

public interface AiBookKeywordService {

    AiBookKeywordResponseDto generateBookKeyword(String emotion,
            String comment,
            String dailySummary);

    String generateBookSummary(String bookTitle, String bookContents, String emotion);

}
