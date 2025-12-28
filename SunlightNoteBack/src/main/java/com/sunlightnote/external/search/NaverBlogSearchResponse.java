package com.sunlightnote.external.search;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NaverBlogSearchResponse {

    private List<Item> items;

    @Getter
    @Setter
    public static class Item {
        private String title;
        private String link;
        private String description;
        private String bloggername;
        private String bloggerlink;
        private String postdate;
    }
}
