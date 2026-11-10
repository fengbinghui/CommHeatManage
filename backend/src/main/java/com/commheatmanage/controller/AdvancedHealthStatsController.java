package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.User;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.service.AdvancedHealthStatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/advanced-health-stats")
public class AdvancedHealthStatsController {

	private final AdvancedHealthStatsService advancedHealthStatsService;
	private final UserMapper userMapper;
	private final ResidentMapper residentMapper;

	public AdvancedHealthStatsController(AdvancedHealthStatsService advancedHealthStatsService,
			UserMapper userMapper, ResidentMapper residentMapper) {
		this.advancedHealthStatsService = advancedHealthStatsService;
		this.userMapper = userMapper;
		this.residentMapper = residentMapper;
	}

	/**
	 * 检查当前用户是否为管理员
	 */
	private boolean isAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getAuthorities() == null) {
			return false;
		}
		return auth.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_SUPER_ADMIN"));
	}

	/**
	 * 获取当前用户关联的居民ID
	 */
	private Long getCurrentUserResidentId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null) {
			return null;
		}
		User user = userMapper.findByUsername(auth.getName());
		if (user == null || user.getIdCard() == null) {
			return null;
		}
		QueryWrapper<Resident> qw = new QueryWrapper<>();
		qw.eq("id_card", user.getIdCard());
		Resident resident = residentMapper.selectOne(qw);
		return resident != null ? resident.getId() : null;
	}

	/**
	 * 验证用户是否有权限访问指定居民的数据
	 */
	private boolean canAccessResident(Long residentId) {
		if (isAdmin()) {
			return true;
		}
		Long currentResidentId = getCurrentUserResidentId();
		return currentResidentId != null && currentResidentId.equals(residentId);
	}

	// 健康数据统计查询
	@GetMapping("/stats-by-age-group")
	public ResponseEntity<?> getHealthStatsByAgeGroup(@RequestParam(required = false) String ageGroup) {
		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByAgeGroup(ageGroup);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/stats-by-issue-type")
	public ResponseEntity<?> getHealthStatsByIssueType(@RequestParam(required = false) String issueType) {
		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByIssueType(issueType);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/stats-by-date-range")
	public ResponseEntity<?> getHealthStatsByDateRange(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
		Map<String, Object> result = advancedHealthStatsService.getHealthStatsByDateRange(startDate, endDate);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/archive-stats")
	public ResponseEntity<?> getHealthArchiveStats() {
		Map<String, Object> result = advancedHealthStatsService.getHealthArchiveStats();
		return ResponseEntity.ok(result);
	}

	@GetMapping("/notification-reach-stats")
	public ResponseEntity<?> getHealthNotificationReachStats() {
		Map<String, Object> result = advancedHealthStatsService.getHealthNotificationReachStats();
		return ResponseEntity.ok(result);
	}

	// 既往病史分布统计
	@GetMapping("/past-history-distribution")
	public ResponseEntity<?> getPastHistoryDistribution() {
		Map<String, Object> result = advancedHealthStatsService.getPastHistoryDistribution();
		return ResponseEntity.ok(result);
	}

	// 体检异常指标占比统计
	@GetMapping("/abnormal-indicator-stats")
	public ResponseEntity<?> getAbnormalIndicatorStats() {
		Map<String, Object> result = advancedHealthStatsService.getAbnormalIndicatorStats();
		return ResponseEntity.ok(result);
	}

	// 生成社区健康档案建立汇总表
	@GetMapping("/community-health-profile-summary")
	public ResponseEntity<?> generateCommunityHealthProfileSummary() {
		Map<String, Object> result = advancedHealthStatsService.generateCommunityHealthProfileSummary();
		return ResponseEntity.ok(result);
	}

	// 生成各网格居民健康状况统计表
	@GetMapping("/grid-health-status-stats")
	public ResponseEntity<?> generateGridHealthStatusStats() {
		Map<String, Object> result = advancedHealthStatsService.generateGridHealthStatusStats();
		return ResponseEntity.ok(result);
	}

	// 生成健康报告生成与查看情况统计表
	@GetMapping("/report-generation-view-stats")
	public ResponseEntity<?> generateReportGenerationAndViewStats() {
		Map<String, Object> result = advancedHealthStatsService.generateReportGenerationAndViewStats();
		return ResponseEntity.ok(result);
	}

	// 生成重点健康问题分布与管控效果对比分析表
	@GetMapping("/key-health-issue-analysis")
	public ResponseEntity<?> generateKeyHealthIssueAnalysis() {
		Map<String, Object> result = advancedHealthStatsService.generateKeyHealthIssueAnalysis();
		return ResponseEntity.ok(result);
	}

	// 获取居民健康报告列表
	@GetMapping("/resident/{residentId}/health-reports")
	public ResponseEntity<?> getResidentHealthReports(@PathVariable Long residentId) {
		// 权限验证
		if (!canAccessResident(residentId)) {
			return ResponseEntity.status(403).body("无权访问该居民的健康报告");
		}
		List<Map<String, Object>> result = advancedHealthStatsService.getResidentHealthReports(residentId);
		return ResponseEntity.ok(result);
	}

	// 获取居民历史健康信息
	@GetMapping("/resident/{residentId}/historical-info")
	public ResponseEntity<?> getResidentHistoricalHealthInfo(@PathVariable Long residentId) {
		// 权限验证
		if (!canAccessResident(residentId)) {
			return ResponseEntity.status(403).body("无权访问该居民的历史信息");
		}
		Map<String, Object> result = advancedHealthStatsService.getResidentHistoricalHealthInfo(residentId);
		return ResponseEntity.ok(result);
	}

	// 获取居民疫苗接种记录
	@GetMapping("/resident/{residentId}/vaccination-records")
	public ResponseEntity<?> getResidentVaccinationRecords(@PathVariable Long residentId) {
		// 权限验证
		if (!canAccessResident(residentId)) {
			return ResponseEntity.status(403).body("无权访问该居民的疫苗记录");
		}
		List<Map<String, Object>> result = advancedHealthStatsService.getResidentVaccinationRecords(residentId);
		return ResponseEntity.ok(result);
	}
}