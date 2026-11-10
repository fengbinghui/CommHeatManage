package com.commheatmanage.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UpdateNotificationRequest {
	private String title;
	private String content;
	private LocalDateTime eventTime;
	private String location;
	private String targetAudience;
}
