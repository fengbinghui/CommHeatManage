package com.commheatmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("health_notification")
public class HealthNotification {
	@TableId(type = IdType.AUTO)
	private Long id;

	private String title;

	private String content;

	private LocalDateTime eventTime;

	private String location;

	private String publisher;

	private LocalDateTime createdAt;

	private String targetAudience; // 目标人群

	private Boolean isTop; // 是否置顶

	private Boolean isRevoked; // 是否撤销

	private LocalDateTime revokedAt; // 撤销时间

	private String revokedBy; // 撤销人
}