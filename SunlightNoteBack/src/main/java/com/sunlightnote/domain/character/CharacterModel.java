package com.sunlightnote.domain.character;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CharacterModel {
    Long id;
    String type;
    String name;
    String imageUrl;
    String mbti;
    String favorites;
    String hobby;
    String motto;
    LocalDate createdAt;
}
