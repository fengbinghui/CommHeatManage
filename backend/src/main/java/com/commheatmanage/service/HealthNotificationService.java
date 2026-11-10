package com.commheatmanage.service;

import com.commheatmanage.entity.HealthNotification;
import java.util.List;

public interface HealthNotificationService {
	HealthNotification createNotification(String title, String content, java.time.LocalDateTime eventTime,
			String location, String publisher, String targetAudience);

	HealthNotification getNotification(Long id);

	HealthNotification updateNotification(Long id, String title, String content, java.time.LocalDateTime eventTime,
			String location, String targetAudience);

	HealthNotification revokeNotification(Long id, String revokedBy);

	HealthNotification toggleTopStatus(Long id, boolean isTop);

	com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getAllNotifications(int page, int size);

	com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getActiveNotifications(int page, int size);

	com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getTopNotifications(int page, int size);
}