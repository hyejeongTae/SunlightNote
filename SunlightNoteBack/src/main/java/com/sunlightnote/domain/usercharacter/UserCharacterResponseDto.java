package com.sunlightnote.domain.usercharacter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCharacterResponseDto {
    private Long id;
    private Long userId;
    private Long characterId;
    private String characterType;
    private String characterName;
    private String characterImageUrl;
    private String characterMbti;
    private String characterFavorites;
    private String characterHobby;
    private String characterMotto;
    private Boolean isMain;
    private String acquiredDate;
}
