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
@TableName("resident")
public class Resident {
	@TableId(type = IdType.AUTO)
	private Long id;
	private String name;
	private String gender;
	private Integer age;
	private String idCard;
	private String phone;
	private String address;
	private String pastHistory;
	private String allergyHistory;
	private String status; // NORMAL, FROZEN, CANCELLED
	private LocalDateTime statusUpdatedAt;
	private String statusReason;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}