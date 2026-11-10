package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.mapper.ResidentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HealthStatsServiceImplTest extends BaseTest {

	@Mock
	private ResidentMapper residentMapper;

	@Mock
	private HealthReportMapper healthReportMapper;

	@InjectMocks
	private HealthStatsServiceImpl healthStatsService;

	@Test
	void testGetOverviewStats() {
		when(residentMapper.selectCount(null)).thenReturn(100L);
		when(healthReportMapper.selectCount(null)).thenReturn(50L);
		when(healthReportMapper.selectCount(any(QueryWrapper.class))).thenReturn(10L);

		Map<String, Object> result = healthStatsService.getOverviewStats();

		assertNotNull(result);
		assertEquals(100L, result.get("totalResidents"));
		assertEquals(50L, result.get("totalReports"));
		assertEquals(10L, result.get("archivedReports"));
		verify(residentMapper, times(1)).selectCount(null);
		verify(healthReportMapper, times(2)).selectCount(any()); // one for total, one for archived
	}

	@Test
	void testGetResidentStatusStats() {
		when(residentMapper.selectCount(any(QueryWrapper.class))).thenReturn(80L, 5L, 10L, 5L); // normal, pending,
																								// frozen, cancelled

		Map<String, Object> result = healthStatsService.getResidentStatusStats();

		assertNotNull(result);
		assertEquals(80L, result.get("normal"));
		assertEquals(5L, result.get("pendingUpdate"));
		assertEquals(10L, result.get("frozen"));
		assertEquals(5L, result.get("cancelled"));
		verify(residentMapper, times(4)).selectCount(any(QueryWrapper.class));
	}

	@Test
	void testGetReportTypeStats() {
		when(healthReportMapper.selectCount(any(QueryWrapper.class))).thenReturn(40L, 10L, 30L, 20L, 15L, 35L); // general,
																												// special,
																												// viewed,
																												// unviewed,
																												// archived,
																												// unarchived

		Map<String, Object> result = healthStatsService.getReportTypeStats();

		assertNotNull(result);
		assertEquals(40L, result.get("general"));
		assertEquals(10L, result.get("special"));
		assertEquals(30L, result.get("viewed"));
		assertEquals(20L, result.get("unviewed"));
		assertEquals(15L, result.get("archived"));
		assertEquals(35L, result.get("unarchived"));
		verify(healthReportMapper, times(6)).selectCount(any(QueryWrapper.class));
	}
}