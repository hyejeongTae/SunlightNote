package com.sunlightnote.domain.usercharacter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserCharacterRequestDto {
    private Long id;
    private Long userId;
    private Long characterId;
    private String characterType;
    private Boolean isMain;
    private String acquiredDate;
}
