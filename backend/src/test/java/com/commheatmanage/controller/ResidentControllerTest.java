package com.commheatmanage.controller;

import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.service.ResidentService;
import com.commheatmanage.dto.*;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResidentControllerTest extends BaseTest {

	@Mock
	private ResidentService residentService;

	@InjectMocks
	private ResidentController residentController;

	private Resident resident;

	@BeforeEach
	void setUp() {
		resident = createDefaultResident();
	}

	@Test
	void testAdd() {
		when(residentService.addResident(any(Resident.class))).thenReturn(resident);

		ResidentCreateRequest request = new ResidentCreateRequest();
		request.setName("张三");
		request.setGender("男");
		request.setAge(30);
		request.setIdCard("123456789012345678");
		request.setPhone("13800138000");
		request.setAddress("北京市朝阳区");
		request.setPastHistory("高血压");
		request.setAllergyHistory("青霉素过敏");

		ResponseEntity<?> response = residentController.add(request);

		assertEquals(200, response.getStatusCodeValue());
		assertEquals(resident, response.getBody());
		verify(residentService, times(1)).addResident(any(Resident.class));
	}

	@Test
	void testSearch() {
		List<Resident> residents = Arrays.asList(resident);
		when(residentService.searchResidents(any(), any(), any())).thenReturn(residents);

		ResponseEntity<?> response = residentController.search("张三", null, null);

		assertEquals(200, response.getStatusCodeValue());
		assertTrue(response.getBody() instanceof List);
		@SuppressWarnings("unchecked")
		List<Resident> body = (List<Resident>) response.getBody();
		assertEquals(1, body.size());
		assertEquals("张三", body.get(0).getName());
		verify(residentService, times(1)).searchResidents("张三", null, null);
	}

	@Test
	void testUpdate() {
		when(residentService.updateResident(anyLong(), any(Resident.class))).thenReturn(resident);

		ResidentUpdateRequest request = new ResidentUpdateRequest();
		request.setName("张三");
		request.setGender("男");
		request.setAge(31);
		request.setIdCard("123456789012345678");
		request.setPhone("13800138001");
		request.setAddress("北京市海淀区");
		request.setPastHistory("高血压、糖尿病");
		request.setAllergyHistory("青霉素过敏");

		ResponseEntity<?> response = residentController.update(1L, request);

		assertEquals(200, response.getStatusCodeValue());
		verify(residentService, times(1)).updateResident(eq(1L), any(Resident.class));
	}

	@Test
	void testHistory() {
		// 模拟获取居民信息和历史记录
		when(residentService.getResident(anyLong())).thenReturn(resident);
		when(residentService.getResidentHistory(anyLong())).thenReturn(Arrays.asList());

		ResponseEntity<?> response = residentController.history(1L);

		assertEquals(200, response.getStatusCodeValue());
		assertTrue(response.getBody() instanceof java.util.Map);
		java.util.Map<String, Object> body = (java.util.Map<String, Object>) response.getBody();
		assertEquals(resident, body.get("resident"));
		verify(residentService, times(1)).getResident(1L);
		verify(residentService, times(1)).getResidentHistory(1L);
	}
}