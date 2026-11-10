package com.commheatmanage.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
	private String realName;
	private String phone;
	private String idCard;
	private String address;
}
