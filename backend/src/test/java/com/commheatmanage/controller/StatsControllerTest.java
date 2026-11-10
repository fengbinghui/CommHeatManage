package com.commheatmanage.controller;

import com.commheatmanage.BaseTest;
import com.commheatmanage.service.HealthStatsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatsControllerTest extends BaseTest {

	@Mock
	private HealthStatsService healthStatsService;

	@InjectMocks
	private StatsController statsController;

	@Test
	void testStatistics() {
		Map<String, Object> stats = new HashMap<>();
		stats.put("totalResidents", 100L);
		stats.put("totalReports", 50L);
		when(healthStatsService.getOverviewStats()).thenReturn(stats);

		ResponseEntity<?> response = statsController.statistics();

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(stats, response.getBody());
		verify(healthStatsService, times(1)).getOverviewStats();
	}

	@Test
	void testResidentStatusStats() {
		Map<String, Object> stats = new HashMap<>();
		stats.put("normal", 80L);
		stats.put("frozen", 10L);
		stats.put("cancelled", 5L);
		stats.put("pendingUpdate", 5L);
		when(healthStatsService.getResidentStatusStats()).thenReturn(stats);

		ResponseEntity<?> response = statsController.residentStatusStats();

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(stats, response.getBody());
		verify(healthStatsService, times(1)).getResidentStatusStats();
	}

	@Test
	void testReportTypeStats() {
		Map<String, Object> stats = new HashMap<>();
		stats.put("general", 40L);
		stats.put("special", 10L);
		stats.put("viewed", 30L);
		stats.put("unviewed", 20L);
		when(healthStatsService.getReportTypeStats()).thenReturn(stats);

		ResponseEntity<?> response = statsController.reportTypeStats();

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(stats, response.getBody());
		verify(healthStatsService, times(1)).getReportTypeStats();
	}
}