package com.commheatmanage.controller;

import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.service.ResidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HealthAdminControllerTest extends BaseTest {

	@Mock
	private ResidentService residentService;

	@InjectMocks
	private HealthAdminController healthAdminController;

	private Resident resident;

	@BeforeEach
	void setUp() {
		resident = createDefaultResident();
		resident.setStatus("NORMAL");
	}

	@Test
	void testGetResidentsByStatus() {
		List<Resident> residents = Arrays.asList(resident);
		when(residentService.searchResidents(null, null, null)).thenReturn(residents);

		ResponseEntity<List<Resident>> response = healthAdminController.getResidentsByStatus(null);

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(residents, response.getBody());
		verify(residentService, times(1)).searchResidents(null, null, null);
	}

	@Test
	void testGetResidentsBySpecificStatus() {
		List<Resident> residents = Arrays.asList(resident);
		when(residentService.searchResidents(null, null, null)).thenReturn(residents);

		ResponseEntity<List<Resident>> response = healthAdminController.getResidentsByStatus("NORMAL");

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(residents, response.getBody());
		verify(residentService, times(1)).searchResidents(null, null, null);
	}

	@Test
	void testFreezeResident() {
		when(residentService.updateResidentStatus(anyLong(), eq("FROZEN"), anyString(), anyString()))
				.thenReturn(resident);

		ResponseEntity<?> response = healthAdminController.freezeResident(1L, "迁出");

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(resident, response.getBody());
		verify(residentService, times(1)).updateResidentStatus(eq(1L), eq("FROZEN"), eq("迁出"), anyString());
	}

	@Test
	void testCancelResident() {
		when(residentService.updateResidentStatus(anyLong(), eq("CANCELLED"), anyString(), anyString()))
				.thenReturn(resident);

		ResponseEntity<?> response = healthAdminController.cancelResident(1L, "销户");

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(resident, response.getBody());
		verify(residentService, times(1)).updateResidentStatus(eq(1L), eq("CANCELLED"), eq("销户"), anyString());
	}

	@Test
	void testActivateResident() {
		when(residentService.updateResidentStatus(anyLong(), eq("NORMAL"), anyString(), anyString()))
				.thenReturn(resident);

		ResponseEntity<?> response = healthAdminController.activateResident(1L, "重新激活");

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(resident, response.getBody());
		verify(residentService, times(1)).updateResidentStatus(eq(1L), eq("NORMAL"), eq("重新激活"), anyString());
	}
}