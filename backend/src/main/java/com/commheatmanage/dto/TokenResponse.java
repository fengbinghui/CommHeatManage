package com.commheatmanage.dto;

import lombok.Data;

@Data
public class TokenResponse {
	private String token;
	private String role;

	public TokenResponse(String token, String role) {
		this.token = token;
		this.role = role;
	}
}
