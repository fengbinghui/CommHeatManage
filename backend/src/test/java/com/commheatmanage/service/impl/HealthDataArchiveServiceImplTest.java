package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthDataArchive;
import com.commheatmanage.mapper.HealthDataArchiveMapper;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HealthDataArchiveServiceImplTest {

	@Mock
	private HealthDataArchiveMapper healthDataArchiveMapper;

	@InjectMocks
	private HealthDataArchiveServiceImpl healthDataArchiveService;

	private HealthDataArchive sampleArchive;

	@BeforeEach
	void setUp() {
		sampleArchive = new HealthDataArchive();
		sampleArchive.setId(1L);
		sampleArchive.setTableName("health_report");
		sampleArchive.setRecordId(100L);
		sampleArchive.setAction("ARCHIVE");
		sampleArchive.setPerformedBy("admin");
		sampleArchive.setPerformedAt(LocalDateTime.now());
		sampleArchive.setReason("超过保存期限");
		sampleArchive.setOriginalData("{\"title\":\"Sample Report\", \"content\":\"Sample Content\"}");
	}

	@Test
	void testArchiveHealthData() {
		when(healthDataArchiveMapper.insert(any(HealthDataArchive.class))).thenReturn(1);

		HealthDataArchive result = healthDataArchiveService.archiveHealthData(
				"health_report",
				100L,
				"admin",
				"超过保存期限",
				"{\"title\":\"Sample Report\", \"content\":\"Sample Content\"}");

		assertNotNull(result);
		assertEquals("health_report", result.getTableName());
		assertEquals(100L, result.getRecordId());
		assertEquals("ARCHIVE", result.getAction());
		assertEquals("admin", result.getPerformedBy());
		assertEquals("超过保存期限", result.getReason());
		verify(healthDataArchiveMapper, times(1)).insert(any(HealthDataArchive.class));
	}

	@Test
	void testRejectHealthData() {
		when(healthDataArchiveMapper.insert(any(HealthDataArchive.class))).thenReturn(1);

		HealthDataArchive result = healthDataArchiveService.rejectHealthData(
				"health_report",
				100L,
				"admin",
				"重复录入",
				"{\"title\":\"Duplicate Report\", \"content\":\"Duplicate Content\"}");

		assertNotNull(result);
		assertEquals("health_report", result.getTableName());
		assertEquals(100L, result.getRecordId());
		assertEquals("REJECT", result.getAction());
		verify(healthDataArchiveMapper, times(1)).insert(any(HealthDataArchive.class));
	}

	@Test
	void testGetArchivedDataByTable() {
		when(healthDataArchiveMapper.selectList(any(QueryWrapper.class)))
				.thenReturn(Arrays.asList(sampleArchive));

		List<HealthDataArchive> result = healthDataArchiveService.getArchivedDataByTable("health_report");

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals("health_report", result.get(0).getTableName());
		verify(healthDataArchiveMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetRejectedData() {
		when(healthDataArchiveMapper.selectList(any(QueryWrapper.class)))
				.thenReturn(Arrays.asList(sampleArchive));

		List<HealthDataArchive> result = healthDataArchiveService.getRejectedData();

		assertNotNull(result);
		verify(healthDataArchiveMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetArchivedDataByDateRange() {
		LocalDateTime start = LocalDateTime.now().minusDays(1);
		LocalDateTime end = LocalDateTime.now();

		when(healthDataArchiveMapper.selectList(any(QueryWrapper.class)))
				.thenReturn(Arrays.asList(sampleArchive));

		List<HealthDataArchive> result = healthDataArchiveService.getArchivedDataByDateRange(start, end);

		assertNotNull(result);
		verify(healthDataArchiveMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetArchiveRecord() {
		when(healthDataArchiveMapper.selectById(1L)).thenReturn(sampleArchive);

		HealthDataArchive result = healthDataArchiveService.getArchiveRecord(1L);

		assertNotNull(result);
		assertEquals(1L, result.getId());
		verify(healthDataArchiveMapper, times(1)).selectById(1L);
	}
}