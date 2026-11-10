package com.commheatmanage.service.impl;

import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.service.HealthDataArchiveService;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HealthReportServiceImplTest extends BaseTest {

	@Mock
	private HealthReportMapper healthReportMapper;

	@Mock
	private HealthDataArchiveService healthDataArchiveService;

	@InjectMocks
	private HealthReportServiceImpl healthReportService;

	private HealthReport healthReport;

	@BeforeEach
	void setUp() {
		healthReport = createDefaultHealthReport();
	}

	@Test
	void testGenerateReport() {
		when(healthReportMapper.insert(any(HealthReport.class))).thenReturn(1);

		HealthReport result = healthReportService.generateReport(1L, "体检报告", "体检结果：正常");

		assertNotNull(result);
		assertEquals(1L, result.getResidentId());
		assertEquals("体检报告", result.getTitle());
		assertEquals("体检结果：正常", result.getContent());
		assertEquals("GENERAL", result.getReportType());
		assertFalse(result.getArchived());
		assertFalse(result.getViewed());
		verify(healthReportMapper, times(1)).insert(any(HealthReport.class));
	}

	@Test
	void testGenerateReportWithDetails() {
		when(healthReportMapper.insert(any(HealthReport.class))).thenReturn(1);

		HealthReport result = healthReportService.generateReport(1L, "体检报告", "体检结果：正常", "SPECIAL", "admin");

		assertNotNull(result);
		assertEquals(1L, result.getResidentId());
		assertEquals("体检报告", result.getTitle());
		assertEquals("体检结果：正常", result.getContent());
		assertEquals("SPECIAL", result.getReportType());
		assertEquals("admin", result.getGeneratedBy());
		assertFalse(result.getArchived());
		assertFalse(result.getViewed());
		verify(healthReportMapper, times(1)).insert(any(HealthReport.class));
	}

	@Test
	void testGetReport() {
		when(healthReportMapper.selectById(1L)).thenReturn(healthReport);

		HealthReport result = healthReportService.getReport(1L);

		assertEquals(healthReport, result);
		verify(healthReportMapper, times(1)).selectById(1L);
	}

	@Test
	void testArchiveReport() {
		when(healthReportMapper.selectById(1L)).thenReturn(healthReport);
		when(healthReportMapper.updateById(any(HealthReport.class))).thenReturn(1);

		HealthReport result = healthReportService.archiveReport(1L, "admin");

		assertEquals(healthReport, result);
		assertTrue(result.getArchived());
		assertNotNull(result.getArchivedAt());
		assertEquals("admin", result.getArchivedBy());
		verify(healthReportMapper, times(1)).selectById(1L);
		verify(healthReportMapper, times(1)).updateById(any(HealthReport.class));
		// 验证是否记录到了 health_data_archive 表
		verify(healthDataArchiveService, times(1)).archiveHealthData(
				"health_report",
				1L,
				"admin",
				anyString(),
				anyString());
	}

	@Test
	void testArchiveReportNotFound() {
		when(healthReportMapper.selectById(999L)).thenReturn(null);

		assertThrows(IllegalArgumentException.class, () -> {
			healthReportService.archiveReport(999L, "admin");
		});
		verify(healthReportMapper, times(1)).selectById(999L);
		verify(healthReportMapper, never()).updateById(any(HealthReport.class));
	}

	@Test
	void testMarkReportAsViewed() {
		when(healthReportMapper.selectById(1L)).thenReturn(healthReport);
		when(healthReportMapper.updateById(any(HealthReport.class))).thenReturn(1);

		HealthReport result = healthReportService.markReportAsViewed(1L, "resident");

		assertEquals(healthReport, result);
		assertTrue(result.getViewed());
		assertNotNull(result.getViewedAt());
		assertEquals("resident", result.getViewedBy());
		verify(healthReportMapper, times(1)).selectById(1L);
		verify(healthReportMapper, times(1)).updateById(any(HealthReport.class));
	}

	@Test
	void testMarkReportAsViewedNotFound() {
		when(healthReportMapper.selectById(999L)).thenReturn(null);

		assertThrows(IllegalArgumentException.class, () -> {
			healthReportService.markReportAsViewed(999L, "resident");
		});
		verify(healthReportMapper, times(1)).selectById(999L);
		verify(healthReportMapper, never()).updateById(any(HealthReport.class));
	}

	@Test
	void testGetResidentReports() {
		when(healthReportMapper.selectList(any())).thenReturn(Arrays.asList(healthReport));

		List<HealthReport> result = healthReportService.getResidentReports(1L);

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(healthReport, result.get(0));
		verify(healthReportMapper, times(1)).selectList(any());
	}

	@Test
	void testGetResidentReportsByType() {
		when(healthReportMapper.selectList(any())).thenReturn(Arrays.asList(healthReport));

		List<HealthReport> result = healthReportService.getResidentReportsByType(1L, "GENERAL");

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(healthReport, result.get(0));
		verify(healthReportMapper, times(1)).selectList(any());
	}
}