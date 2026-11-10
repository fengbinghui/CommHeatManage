package com.commheatmanage.dto;

import lombok.Data;

@Data
public class ArchiveRequest {
	private String tableName;
	private Long recordId;
	private String reason;
	private String originalData;
}
