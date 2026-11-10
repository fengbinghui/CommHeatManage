package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthNotification;
import com.commheatmanage.mapper.HealthNotificationMapper;
import com.commheatmanage.service.HealthNotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HealthNotificationServiceImpl implements HealthNotificationService {

	private final HealthNotificationMapper healthNotificationMapper;

	public HealthNotificationServiceImpl(HealthNotificationMapper healthNotificationMapper) {
		this.healthNotificationMapper = healthNotificationMapper;
	}

	@Override
	@Transactional
	public HealthNotification createNotification(String title, String content, LocalDateTime eventTime,
			String location, String publisher, String targetAudience) {
		HealthNotification notification = new HealthNotification();
		notification.setTitle(title);
		notification.setContent(content);
		notification.setEventTime(eventTime);
		notification.setLocation(location);
		notification.setPublisher(publisher);
		notification.setTargetAudience(targetAudience);
		notification.setCreatedAt(LocalDateTime.now());
		notification.setIsTop(false);
		notification.setIsRevoked(false);

		healthNotificationMapper.insert(notification);
		return notification;
	}

	@Override
	public HealthNotification getNotification(Long id) {
		return healthNotificationMapper.selectById(id);
	}

	@Override
	@Transactional
	public HealthNotification updateNotification(Long id, String title, String content, LocalDateTime eventTime,
			String location, String targetAudience) {
		HealthNotification notification = healthNotificationMapper.selectById(id);
		if (notification == null) {
			throw new IllegalArgumentException("Notification not found: " + id);
		}

		if (!notification.getIsRevoked()) { // 只有未撤销的通知才能编辑
			notification.setTitle(title);
			notification.setContent(content);
			notification.setEventTime(eventTime);
			notification.setLocation(location);
			notification.setTargetAudience(targetAudience);

			healthNotificationMapper.updateById(notification);
		}

		return notification;
	}

	@Override
	@Transactional
	public HealthNotification revokeNotification(Long id, String revokedBy) {
		HealthNotification notification = healthNotificationMapper.selectById(id);
		if (notification == null) {
			throw new IllegalArgumentException("Notification not found: " + id);
		}

		notification.setIsRevoked(true);
		notification.setRevokedAt(LocalDateTime.now());
		notification.setRevokedBy(revokedBy);

		healthNotificationMapper.updateById(notification);
		return notification;
	}

	@Override
	@Transactional
	public HealthNotification toggleTopStatus(Long id, boolean isTop) {
		HealthNotification notification = healthNotificationMapper.selectById(id);
		if (notification == null) {
			throw new IllegalArgumentException("Notification not found: " + id);
		}

		notification.setIsTop(isTop);
		healthNotificationMapper.updateById(notification);
		return notification;
	}

	@Override
	public com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getAllNotifications(int page, int size) {
		com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthNotification> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
				page, size);
		return healthNotificationMapper.selectPage(pageParam, null);
	}

	@Override
	public com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getActiveNotifications(int page, int size) {
		com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthNotification> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
				page, size);
		QueryWrapper<HealthNotification> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_revoked", false).orderByDesc("is_top").orderByDesc("created_at");
		return healthNotificationMapper.selectPage(pageParam, queryWrapper);
	}

	@Override
	public com.baomidou.mybatisplus.core.metadata.IPage<HealthNotification> getTopNotifications(int page, int size) {
		com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthNotification> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
				page, size);
		QueryWrapper<HealthNotification> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_top", true).eq("is_revoked", false).orderByDesc("created_at");
		return healthNotificationMapper.selectPage(pageParam, queryWrapper);
	}
}