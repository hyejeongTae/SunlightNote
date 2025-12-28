package com.sunlightnote.domain.recommend.recipe;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeDto {
    private String name;
    private String shortDesc;
    private Integer cookTimeMin;
    private String youtubeUrl;
    private String thumbnailUrl;
}
