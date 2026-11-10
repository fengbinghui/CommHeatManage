package com.commheatmanage.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
	private String username;
	private String phone;
	private String idCard;
	private String newPassword;
}
