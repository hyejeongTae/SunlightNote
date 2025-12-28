package com.sunlightnote.domain.recommend.book;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private String thumbnailUrl;
    private String summary;
    private String detailUrl;

    public BookDto() {
    }

    public BookDto(Long id, String title, String author, String thumbnailUrl, String summary, String detailUrl) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.thumbnailUrl = thumbnailUrl;
        this.summary = summary;
        this.detailUrl = detailUrl;
    }
}
