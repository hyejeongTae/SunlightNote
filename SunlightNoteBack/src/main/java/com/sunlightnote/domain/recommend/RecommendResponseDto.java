package com.sunlightnote.domain.recommend;

import com.sunlightnote.domain.recommend.book.BookDto;
import com.sunlightnote.domain.recommend.cafe.CafeDto;
import com.sunlightnote.domain.recommend.recipe.RecipeDto;
import com.sunlightnote.domain.recommend.type.CharacterType;
import com.sunlightnote.domain.recommend.type.RecommendCategory;
import com.sunlightnote.domain.recommend.trail.TrailDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecommendResponseDto {

    private RecommendCategory category; // BOOK / CAFE / WALK / RECIPE
    private CharacterType characterType; // EARTH / GRASS / WATER / WIND

    private String recommendationComment; // AI가 생성한 추천 사유 (말풍선 표시용)

    // 1) 책(바람)
    private String title;
    private String author;
    private String thumbnailUrl;
    private String summary;
    private String detailUrl;

    // 2) 카페(물)
    private String cafeName;
    private String cafeRegion;
    private String cafeAddress;
    private String signatureMenu;
    private String cafeHighlight;
    private String cafeUrl;
    private Double cafeLat;
    private Double cafeLng;

    // 3) 산책로(풀)
    private String trailName;
    private String trailRegion;
    private String trailAddress;
    private String trailHighlight;
    private Double trailLat;
    private Double trailLng;

    // 4) 레시피(흙)
    private String recipeName;
    private String recipeShortDesc;
    private Integer recipeCookTimeMin;
    private String recipeYoutubeUrl;

    public RecommendResponseDto() {
    }

    // ==========================
    // 타입별 Factory 메서드
    // ==========================

    /**
     * 책 추천 응답 생성 (바람 타입 전용)
     */
    public static RecommendResponseDto fromBook(CharacterType characterType, BookDto bookDto) {
        RecommendResponseDto dto = new RecommendResponseDto();
        dto.setCategory(RecommendCategory.BOOK);
        dto.setCharacterType(characterType);

        if (bookDto != null) {
            dto.setTitle(bookDto.getTitle());
            dto.setAuthor(bookDto.getAuthor());
            dto.setThumbnailUrl(bookDto.getThumbnailUrl());
            dto.setSummary(bookDto.getSummary());
            dto.setDetailUrl(bookDto.getDetailUrl());
        }

        return dto;
    }

    /**
     * 카페 추천 응답 생성 (물 타입 전용)
     */
    public static RecommendResponseDto fromCafe(CharacterType characterType, CafeDto cafeDto) {
        RecommendResponseDto dto = new RecommendResponseDto();
        dto.setCategory(RecommendCategory.CAFE);
        dto.setCharacterType(characterType);

        if (cafeDto != null) {
            dto.setCafeName(cafeDto.getName());
            dto.setCafeRegion(cafeDto.getRegion());
            dto.setCafeAddress(cafeDto.getAddress());
            dto.setSignatureMenu(cafeDto.getSignatureMenu());
            dto.setCafeHighlight(cafeDto.getHighlight());
            dto.setCafeUrl(cafeDto.getUrl());
            dto.setCafeLat(cafeDto.getLatitude());
            dto.setCafeLng(cafeDto.getLongitude());
        }

        return dto;
    }

    /**
     * 산책로 추천 응답 생성 (풀 타입 전용)
     */
    public static RecommendResponseDto fromTrail(CharacterType characterType, TrailDto trailDto) {
        RecommendResponseDto dto = new RecommendResponseDto();
        dto.setCategory(RecommendCategory.TRAIL);
        dto.setCharacterType(characterType);

        if (trailDto != null) {
            dto.setTrailName(trailDto.getName());
            dto.setTrailRegion(trailDto.getRegion());
            dto.setTrailAddress(trailDto.getAddress());
            dto.setTrailHighlight(trailDto.getHighlight());
            dto.setTrailLat(trailDto.getLatitude());
            dto.setTrailLng(trailDto.getLongitude());
        }

        return dto;
    }

    /**
     * 레시피 추천 응답 생성 (흙 타입 전용)
     */
    public static RecommendResponseDto fromRecipe(CharacterType characterType, RecipeDto recipeDto) {
        RecommendResponseDto dto = new RecommendResponseDto();
        dto.setCategory(RecommendCategory.RECIPE);
        dto.setCharacterType(characterType);

        if (recipeDto != null) {
            dto.setRecipeName(recipeDto.getName());
            dto.setRecipeShortDesc(recipeDto.getShortDesc());
            dto.setRecipeCookTimeMin(recipeDto.getCookTimeMin());
            dto.setRecipeYoutubeUrl(recipeDto.getYoutubeUrl());
        }

        return dto;
    }
}
