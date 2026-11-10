package com.commheatmanage;

import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.User;
import com.commheatmanage.entity.UserRole;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;

/**
 * 基础测试类，用于提供通用的测试对象和方法
 */
public class BaseTest {

	protected final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	/**
	 * 创建一个默认的居民对象用于测试
	 */
	protected Resident createDefaultResident() {
		Resident resident = new Resident();
		resident.setId(1L);
		resident.setName("张三");
		resident.setGender("男");
		resident.setAge(30);
		resident.setIdCard("123456789012345678");
		resident.setPhone("13800138000");
		resident.setAddress("北京市朝阳区");
		resident.setPastHistory("高血压");
		resident.setAllergyHistory("青霉素过敏");
		return resident;
	}

	/**
	 * 创建一个默认的用户对象用于测试
	 */
	protected User createDefaultUser() {
		User user = new User();
		user.setId(1L);
		user.setUsername("testuser");
		user.setPassword(passwordEncoder.encode("password123"));
		user.setRole(UserRole.ROLE_RESIDENT.name());
		user.setActive(true);
		return user;
	}

	/**
	 * 创建一个带手机号的用户对象用于测试
	 */
	protected User createDefaultUserWithPhone() {
		User user = createDefaultUser();
		user.setPhone("13812345678");
		return user;
	}

	/**
	 * 创建一个非活跃用户对象用于测试
	 */
	protected User createInactiveUser() {
		User user = createDefaultUser();
		user.setActive(false);
		return user;
	}

	/**
	 * 创建一个默认的健康报告对象用于测试
	 */
	protected HealthReport createDefaultHealthReport() {
		HealthReport report = new HealthReport();
		report.setId(1L);
		report.setResidentId(1L);
		report.setTitle("体检报告");
		report.setContent("体检结果：正常");
		report.setReportType("GENERAL");
		report.setGeneratedAt(LocalDateTime.now());
		report.setViewed(false);
		report.setArchived(false);
		return report;
	}
}