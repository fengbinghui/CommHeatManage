package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.ResidentHistory;
import com.commheatmanage.mapper.ResidentHistoryMapper;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.service.HealthDataArchiveService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResidentServiceImplTest extends BaseTest {

	@Mock
	private ResidentMapper residentMapper;

	@Mock
	private ResidentHistoryMapper residentHistoryMapper;

	@Mock
	private HealthDataArchiveService healthDataArchiveService;

	@InjectMocks
	private ResidentServiceImpl residentService;

	private Resident resident;

	@BeforeEach
	void setUp() {
		resident = createDefaultResident();
	}

	@Test
	void testAddResident() {
		when(residentMapper.insert(any(Resident.class))).thenReturn(1);

		Resident result = residentService.addResident(resident);

		assertEquals(resident, result);
		verify(residentMapper, times(1)).insert(any(Resident.class));
	}

	@Test
	void testUpdateResidentImmediateFields() {
		Resident updatedResident = new Resident();
		updatedResident.setPhone("13800138001");
		updatedResident.setAddress("北京市海淀区");
		updatedResident.setPastHistory("高血压、糖尿病");

		when(residentMapper.selectById(1L)).thenReturn(resident);
		when(residentMapper.updateById(any(Resident.class))).thenReturn(1);

		Resident result = residentService.updateResident(1L, updatedResident);

		assertEquals(resident, result); // 返回的应该是更新后的现有居民
		assertEquals("13800138001", resident.getPhone());
		assertEquals("北京市海淀区", resident.getAddress());
		assertEquals("高血压、糖尿病", resident.getPastHistory());
		verify(residentMapper, times(1)).selectById(eq(1L));
		verify(residentMapper, times(1)).updateById(any(Resident.class));
		verify(residentHistoryMapper, never()).insert(any(ResidentHistory.class)); // 不应该创建历史记录
	}

	@Test
	void testUpdateResidentCoreFields() {
		Resident updatedResident = new Resident();
		updatedResident.setName("李四"); // 核心字段，需要审批
		updatedResident.setPhone("13800138001"); // 非核心字段，直接更新

		when(residentMapper.selectById(1L)).thenReturn(resident);
		when(residentMapper.updateById(any(Resident.class))).thenReturn(1);
		when(residentHistoryMapper.insert(any(ResidentHistory.class))).thenReturn(1);

		Resident result = residentService.updateResident(1L, updatedResident);

		assertEquals(resident, result);
		assertEquals("13800138001", resident.getPhone()); // 非核心字段已更新
		assertEquals("张三", resident.getName()); // 核心字段未更新
		verify(residentMapper, times(1)).selectById(eq(1L));
		verify(residentMapper, times(1)).updateById(any(Resident.class)); // 非核心字段已更新
		verify(residentHistoryMapper, times(1)).insert(any(ResidentHistory.class)); // 创建历史记录
	}

	@Test
	void testGetResident() {
		when(residentMapper.selectById(1L)).thenReturn(resident);

		Resident result = residentService.getResident(1L);

		assertEquals(resident, result);
		verify(residentMapper, times(1)).selectById(1L);
	}

	@Test
	void testSearchResidents() {
		List<Resident> residentsList = Arrays.asList(resident);
		when(residentMapper.selectList(any(QueryWrapper.class))).thenReturn(residentsList);

		List<Resident> result = residentService.searchResidents("张三", null, null);

		assertEquals(1, result.size());
		assertEquals("张三", result.get(0).getName());
		verify(residentMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testGetResidentHistory() {
		List<ResidentHistory> historyList = Arrays.asList(new ResidentHistory());
		when(residentHistoryMapper.selectList(any(QueryWrapper.class))).thenReturn(historyList);

		List<ResidentHistory> result = residentService.getResidentHistory(1L);

		assertEquals(1, result.size());
		verify(residentHistoryMapper, times(1)).selectList(any(QueryWrapper.class));
	}

	@Test
	void testApproveHistory() {
		ResidentHistory history = new ResidentHistory();
		history.setId(1L);
		history.setResidentId(1L);
		history.setProposedData("{\"name\":\"李四\",\"phone\":\"13800138001\"}");
		history.setStatus("PENDING");

		Resident residentForHistory = new Resident();
		residentForHistory.setId(1L);
		residentForHistory.setName("张三");
		residentForHistory.setPhone("13800138000");

		when(residentHistoryMapper.selectById(1L)).thenReturn(history);
		when(residentMapper.selectById(1L)).thenReturn(residentForHistory);
		when(residentMapper.updateById(any(Resident.class))).thenReturn(1);
		when(residentHistoryMapper.updateById(any(ResidentHistory.class))).thenReturn(1);

		residentService.approveHistory(1L, "admin");

		assertEquals("李四", residentForHistory.getName());
		assertEquals("13800138001", residentForHistory.getPhone());
		assertEquals("APPROVED", history.getStatus());
		verify(residentHistoryMapper, times(1)).selectById(eq(1L));
		verify(residentMapper, times(1)).selectById(eq(1L));
		verify(residentMapper, times(1)).updateById(any(Resident.class));
		verify(residentHistoryMapper, times(1)).updateById(any(ResidentHistory.class));
	}
}