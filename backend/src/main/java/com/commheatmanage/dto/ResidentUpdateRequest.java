package com.commheatmanage.dto;

import lombok.Data;

@Data
public class ResidentUpdateRequest {
	private String name;
	private String gender;
	private Integer age;
	private String idCard;
	private String phone;
	private String address;
	private String pastHistory;
	private String allergyHistory;
}
