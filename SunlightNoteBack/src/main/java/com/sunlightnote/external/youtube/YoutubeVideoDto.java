package com.sunlightnote.external.youtube;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YoutubeVideoDto {
    private String videoId;
    private String title;
    private String channelTitle;
    private String thumbnailUrl;
    private String description;
    private String duration; // ISO 8601 format (e.g., PT15M33S)
    private String publishTime;
}
