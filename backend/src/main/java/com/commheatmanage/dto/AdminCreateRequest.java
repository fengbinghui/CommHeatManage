package com.commheatmanage.dto;

import lombok.Data;

@Data
public class AdminCreateRequest {
	private String username;
	private String password;
	private String phone;
	private String idCard;
	private String role;
}
