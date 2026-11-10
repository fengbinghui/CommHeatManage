package com.commheatmanage.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class EntityTest {

	@Test
	void testResidentEntity() {
		Resident resident = new Resident();

		// 测试设置和获取属性
		resident.setId(1L);
		resident.setName("张三");
		resident.setGender("男");
		resident.setAge(30);
		resident.setIdCard("123456789012345678");
		resident.setPhone("13800138000");
		resident.setAddress("北京市朝阳区");
		resident.setPastHistory("高血压");
		resident.setAllergyHistory("青霉素过敏");

		assertEquals(1L, resident.getId());
		assertEquals("张三", resident.getName());
		assertEquals("男", resident.getGender());
		assertEquals(Integer.valueOf(30), resident.getAge());
		assertEquals("123456789012345678", resident.getIdCard());
		assertEquals("13800138000", resident.getPhone());
		assertEquals("北京市朝阳区", resident.getAddress());
		assertEquals("高血压", resident.getPastHistory());
		assertEquals("青霉素过敏", resident.getAllergyHistory());
	}

	@Test
	void testHealthReportEntity() {
		HealthReport report = new HealthReport();

		LocalDateTime now = LocalDateTime.now();

		report.setId(1L);
		report.setResidentId(1L);
		report.setTitle("体检报告");
		report.setContent("体检结果：正常");
		report.setGeneratedAt(now);
		report.setArchived(false);
		report.setArchivedAt(now);

		assertEquals(1L, report.getId());
		assertEquals(1L, report.getResidentId());
		assertEquals("体检报告", report.getTitle());
		assertEquals("体检结果：正常", report.getContent());
		assertEquals(now, report.getGeneratedAt());
		assertFalse(report.getArchived());
		assertEquals(now, report.getArchivedAt());
	}

	@Test
	void testUserEntity() {
		User user = new User();

		user.setId(1L);
		user.setUsername("testuser");
		user.setPassword("password123");
		user.setRole("ROLE_USER");
		user.setPhone("13800138000");
		user.setIdCard("123456789012345678");
		user.setActive(true);

		assertEquals(1L, user.getId());
		assertEquals("testuser", user.getUsername());
		assertEquals("password123", user.getPassword());
		assertEquals("ROLE_USER", user.getRole());
		assertEquals("13800138000", user.getPhone());
		assertEquals("123456789012345678", user.getIdCard());
		assertTrue(user.getActive());
	}

	@Test
	void testResidentHistoryEntity() {
		ResidentHistory history = new ResidentHistory();
		LocalDateTime now = LocalDateTime.now();

		history.setId(1L);
		history.setResidentId(1L);
		history.setChangedBy("admin");
		history.setChangeSummary("修改电话号码");
		history.setProposedData("{\"phone\":\"13800138001\"}");
		history.setStatus("PENDING");
		history.setApprovedBy("admin");
		history.setApprovedAt(now);
		history.setChangedAt(now);

		assertEquals(1L, history.getId());
		assertEquals(1L, history.getResidentId());
		assertEquals("admin", history.getChangedBy());
		assertEquals("修改电话号码", history.getChangeSummary());
		assertEquals("{\"phone\":\"13800138001\"}", history.getProposedData());
		assertEquals("PENDING", history.getStatus());
		assertEquals("admin", history.getApprovedBy());
		assertEquals(now, history.getApprovedAt());
		assertEquals(now, history.getChangedAt());
	}
}