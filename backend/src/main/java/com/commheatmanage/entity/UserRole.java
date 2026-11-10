package com.commheatmanage.entity;

public enum UserRole {
	ROLE_RESIDENT("居民用户"),
	ROLE_ADMIN("普通管理员"),
	ROLE_SUPER_ADMIN("超级管理员");

	private final String description;

	UserRole(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}
}