package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthNotification;
import com.commheatmanage.mapper.HealthNotificationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HealthNotificationServiceImplTest {

	@Mock
	private HealthNotificationMapper healthNotificationMapper;

	@InjectMocks
	private HealthNotificationServiceImpl healthNotificationService;

	private HealthNotification sampleNotification;

	@BeforeEach
	void setUp() {
		sampleNotification = new HealthNotification();
		sampleNotification.setId(1L);
		sampleNotification.setTitle("健康讲座通知");
		sampleNotification.setContent("本周六上午9点在社区中心举办健康讲座");
		sampleNotification.setEventTime(LocalDateTime.now().plusDays(1));
		sampleNotification.setLocation("社区中心");
		sampleNotification.setPublisher("admin");
		sampleNotification.setTargetAudience("全体居民");
		sampleNotification.setCreatedAt(LocalDateTime.now());
		sampleNotification.setIsTop(false);
		sampleNotification.setIsRevoked(false);
	}

	@Test
	void testCreateNotification() {
		when(healthNotificationMapper.insert(any(HealthNotification.class))).thenReturn(1);

		HealthNotification result = healthNotificationService.createNotification(
				"健康讲座通知",
				"本周六上午9点在社区中心举办健康讲座",
				LocalDateTime.now().plusDays(1),
				"社区中心",
				"admin",
				"全体居民");

		assertNotNull(result);
		assertEquals("健康讲座通知", result.getTitle());
		assertEquals("admin", result.getPublisher());
		assertFalse(result.getIsTop());
		assertFalse(result.getIsRevoked());
		verify(healthNotificationMapper, times(1)).insert(any(HealthNotification.class));
	}

	@Test
	void testGetNotification() {
		when(healthNotificationMapper.selectById(1L)).thenReturn(sampleNotification);

		HealthNotification result = healthNotificationService.getNotification(1L);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		verify(healthNotificationMapper, times(1)).selectById(1L);
	}

	@Test
	void testUpdateNotification() {
		when(healthNotificationMapper.selectById(1L)).thenReturn(sampleNotification);
		when(healthNotificationMapper.updateById(any(HealthNotification.class))).thenReturn(1);

		HealthNotification result = healthNotificationService.updateNotification(
				1L,
				"更新后的健康讲座通知",
				"本周日上午9点在社区中心举办健康讲座",
				LocalDateTime.now().plusDays(2),
				"社区中心2楼",
				"中老年居民");

		assertNotNull(result);
		assertEquals("更新后的健康讲座通知", result.getTitle());
		verify(healthNotificationMapper, times(1)).selectById(1L);
		verify(healthNotificationMapper, times(1)).updateById(any(HealthNotification.class));
	}

	@Test
	void testRevokeNotification() {
		when(healthNotificationMapper.selectById(1L)).thenReturn(sampleNotification);
		when(healthNotificationMapper.updateById(any(HealthNotification.class))).thenReturn(1);

		HealthNotification result = healthNotificationService.revokeNotification(1L, "admin");

		assertNotNull(result);
		assertTrue(result.getIsRevoked());
		assertEquals("admin", result.getRevokedBy());
		verify(healthNotificationMapper, times(1)).selectById(1L);
		verify(healthNotificationMapper, times(1)).updateById(any(HealthNotification.class));
	}

	@Test
	void testToggleTopStatus() {
		when(healthNotificationMapper.selectById(1L)).thenReturn(sampleNotification);
		when(healthNotificationMapper.updateById(any(HealthNotification.class))).thenReturn(1);

		HealthNotification result = healthNotificationService.toggleTopStatus(1L, true);

		assertNotNull(result);
		assertTrue(result.getIsTop());
		verify(healthNotificationMapper, times(1)).selectById(1L);
		verify(healthNotificationMapper, times(1)).updateById(any(HealthNotification.class));
	}

	@Test
	void testGetAllNotifications() {
		when(healthNotificationMapper.selectList(isNull()))
				.thenReturn(Arrays.asList(sampleNotification));

		List<HealthNotification> result = healthNotificationService.getAllNotifications();

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(healthNotificationMapper, times(1)).selectList(isNull());
	}

	@Test
	void testGetActiveNotifications() {
		when(healthNotificationMapper.selectList(any(QueryWrapper.class)))
				.thenReturn(Arrays.asList(sampleNotification));

		List<HealthNotification> result = healthNotificationService.getActiveNotifications();

		assertNotNull(result);
		verify(healthNotificationMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetTopNotifications() {
		when(healthNotificationMapper.selectList(any(QueryWrapper.class)))
				.thenReturn(Arrays.asList(sampleNotification));

		List<HealthNotification> result = healthNotificationService.getTopNotifications();

		assertNotNull(result);
		verify(healthNotificationMapper, times(1)).selectList(any(QueryWrapper.class));
	}
}