package com.commheatmanage.entity;

public enum ReportType {
	GENERAL("常规体检报告"),
	SPECIAL("专项健康评估报告");

	private final String description;

	ReportType(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}
}