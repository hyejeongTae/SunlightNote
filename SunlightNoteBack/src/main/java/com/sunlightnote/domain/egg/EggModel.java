package com.sunlightnote.domain.egg;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class EggModel {
    Long id;
    Long userId;
    Long eggId;
    String type;
    int requiredLoginDays;
    LocalDate obtainedAt;
    char hatchedYn;
    Long hatchedCharacterId;
}
