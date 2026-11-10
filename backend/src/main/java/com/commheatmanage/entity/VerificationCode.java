package com.commheatmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("verification_code")
public class VerificationCode {
	@TableId(type = IdType.AUTO)
	private Long id;

	private String phone;
	private String code;
	private LocalDateTime expiryTime;
	private LocalDateTime createdAt;
	private Boolean used;
}
