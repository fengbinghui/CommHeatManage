package com.commheatmanage.dto;

import lombok.Data;

@Data
public class CreateAdminRequest {
	private String username;
	private String password;
	private String role;
	private String phone;
	private String idCard;
}
