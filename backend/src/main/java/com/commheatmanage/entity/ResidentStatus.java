package com.commheatmanage.entity;

public enum ResidentStatus {
	NORMAL("正常有效"),
	PENDING_UPDATE("信息待更新"),
	FROZEN("档案冻结"),
	CANCELLED("档案注销");

	private final String description;

	ResidentStatus(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}
}