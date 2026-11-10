package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.mapper.HealthNotificationMapper;
import com.commheatmanage.mapper.ResidentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdvancedHealthStatsServiceImplTest extends BaseTest {

	@Mock
	private ResidentMapper residentMapper;

	@Mock
	private HealthReportMapper healthReportMapper;

	@Mock
	private HealthNotificationMapper healthNotificationMapper;

	@InjectMocks
	private AdvancedHealthStatsServiceImpl advancedHealthStatsService;

	private Resident sampleResident;
	private HealthReport sampleReport;

	@BeforeEach
	void setUp() {
		sampleResident = createDefaultResident();
		sampleResident.setAge(35);
		sampleResident.setPastHistory("高血压");
		sampleResident.setStatus("NORMAL");

		sampleReport = new HealthReport();
		sampleReport.setId(1L);
		sampleReport.setResidentId(1L);
		sampleReport.setTitle("健康检查报告");
		sampleReport.setContent("血压偏高，建议定期监测");
		sampleReport.setReportType("GENERAL");
		sampleReport.setGeneratedAt(LocalDateTime.now());
		sampleReport.setViewed(true);
		sampleReport.setGeneratedBy("医生");
	}

	@Test
	void testGetHealthStatsByAgeGroup() {
		when(residentMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(sampleResident));
		when(healthReportMapper.selectCount(any(QueryWrapper.class))).thenReturn(5L);

		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByAgeGroup("36-60");

		assertNotNull(result);
		assertTrue(result.containsKey("total"));
		assertTrue(result.containsKey("reportCount"));
		verify(residentMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetHealthStatsByIssueType() {
		when(healthReportMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(sampleReport));

		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByIssueType("GENERAL");

		assertNotNull(result);
		assertTrue(result.containsKey("total"));
		verify(healthReportMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetHealthStatsByDateRange() {
		when(healthReportMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(sampleReport));

		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByDateRange(
				LocalDate.now().minusDays(7),
				LocalDate.now());

		assertNotNull(result);
		assertTrue(result.containsKey("total"));
		verify(healthReportMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetHealthArchiveStats() {
		when(healthReportMapper.selectCount(any(QueryWrapper.class))).thenReturn(100L, 10L);

		Map<String, Object> result = advancedHealthStatsService.getHealthArchiveStats();

		assertNotNull(result);
		// Implementation returns xAxisData and seriesData
		assertTrue(result.containsKey("xAxisData"));
		assertTrue(result.containsKey("seriesData"));
	}

	@Test
	void testGetPastHistoryDistribution() {
		when(residentMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(sampleResident));

		Map<String, Object> result = advancedHealthStatsService.getPastHistoryDistribution();

		assertNotNull(result);
		assertTrue(result.containsKey("distribution"));
		assertTrue(result.containsKey("totalWithHistory"));
		verify(residentMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGenerateCommunityHealthProfileSummary() {
		when(residentMapper.selectCount(isNull())).thenReturn(1000L);
		when(healthReportMapper.selectCount(isNull())).thenReturn(800L);

		// Mock resident status queries
		when(residentMapper.selectCount(any(QueryWrapper.class))).thenReturn(800L, 100L, 50L, 50L); // NORMAL, FROZEN,
																									// CANCELLED,
																									// PENDING_UPDATE

		Map<String, Object> result = advancedHealthStatsService.generateCommunityHealthProfileSummary();

		assertNotNull(result);
		assertTrue(result.containsKey("totalResidents"));
		assertTrue(result.containsKey("totalReports"));
		assertTrue(result.containsKey("residentStatusStats"));
		assertTrue(result.containsKey("ageGroupStats"));
	}

	@Test
	void testGetResidentHealthReports() {
		when(healthReportMapper.selectList(any(QueryWrapper.class))).thenReturn(Arrays.asList(sampleReport));

		List<Map<String, Object>> result = advancedHealthStatsService.getResidentHealthReports(1L);

		assertNotNull(result);
		assertFalse(result.isEmpty());
		assertEquals(1, result.size());
		verify(healthReportMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetResidentHistoricalHealthInfo() {
		when(residentMapper.selectById(1L)).thenReturn(sampleResident);
		when(healthReportMapper.selectCount(any(QueryWrapper.class))).thenReturn(5L);

		Map<String, Object> result = advancedHealthStatsService.getResidentHistoricalHealthInfo(1L);

		assertNotNull(result);
		assertEquals(1L, result.get("id"));
		assertEquals("张三", result.get("name"));
		verify(residentMapper, times(1)).selectById(1L);
	}
}