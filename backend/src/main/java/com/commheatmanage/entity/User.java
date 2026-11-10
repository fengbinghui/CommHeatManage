package com.commheatmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User {
	@TableId(type = IdType.AUTO)
	private Long id;
	private String username;
	private String password;
	private String role; // ROLE_RESIDENT, ROLE_ADMIN, ROLE_SUPER_ADMIN
	private String phone;
	private String idCard;
	private Boolean active;
	private Boolean emailVerified;
	private LocalDateTime createdAt;
	private LocalDateTime lastLoginAt;
	private String realName;
	private String address;
}