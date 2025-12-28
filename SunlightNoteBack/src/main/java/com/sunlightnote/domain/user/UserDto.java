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
public class UserDto {
	private Long id;
	private String email;
	private String password;
	private String nickname;
	private String gender;
	private LocalDate birthdate;
	private boolean status;
	private LocalDate createdAt;
	private LocalDate updatedAt;


	public UserDto(Long id, String email, String password, String nickname, String gender, LocalDate birthdate,
			boolean status, LocalDate createdAt, LocalDate updatedAt) {
		super();
		this.id = id;
		this.email = email;
		this.password = password;
		this.nickname = nickname;
		this.gender = gender;
		this.birthdate = birthdate;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}



	@Override
	public String toString() {
		return "User [id=" + id + ", email=" + email + ", password=" + password + ", nickname=" + nickname + ", gender="
				+ gender + ", birthdate=" + birthdate + ", status=" + status + ", createdAt=" + createdAt
				+ ", updatedAt=" + updatedAt + "]";
	}



}
