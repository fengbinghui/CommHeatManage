package com.commheatmanage.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserProfileResponse {
	private Long id;
	private String username;
	private String role;
	private String phone;
	private String idCard;
	private String realName;
	private String address;
	private Boolean active;
	private Boolean emailVerified;
	private LocalDateTime createdAt;
	private LocalDateTime lastLoginAt;
}
