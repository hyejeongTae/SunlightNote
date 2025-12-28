package com.sunlightnote.domain.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserModel {
    private Long id;
    private String email;
    private Long kakaoId;
    private String password;
    private String nickname;
    private String gender;
    private LocalDate birthdate;
    private boolean status;
    private LocalDate createdAt;
    private LocalDate updatedAt;


}
