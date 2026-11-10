package com.commheatmanage.dto;

import lombok.Data;

@Data
public class GenerateReportRequest {
	private Long residentId;
	private String title;
	private String content;
	private String reportType;
}
