package com.commheatmanage.dto;

import lombok.Data;

@Data
public class StatusUpdateRequest {
	private String status;
	private String reason;
}
