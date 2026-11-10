package com.commheatmanage.dto;

import lombok.Data;

@Data
public class RestoreResponse {
	private boolean success;
	private String message;

	public RestoreResponse(boolean success, String message) {
		this.success = success;
		this.message = message;
	}
}
