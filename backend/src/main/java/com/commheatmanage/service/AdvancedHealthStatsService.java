package com.commheatmanage.service;

import java.util.List;
import java.util.Map;

public interface AdvancedHealthStatsService {
	// 健康数据统计查询
	Map<String, Object> getHealthStatsByAgeGroup(String ageGroup);

	Map<String, Object> getHealthStatsByIssueType(String issueType);

	Map<String, Object> getHealthStatsByDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate);

	Map<String, Object> getHealthArchiveStats();

	Map<String, Object> getHealthNotificationReachStats();

	// 既往病史分布统计
	Map<String, Object> getPastHistoryDistribution();

	// 体检异常指标占比统计
	Map<String, Object> getAbnormalIndicatorStats();

	// 生成社区健康档案建立汇总表
	Map<String, Object> generateCommunityHealthProfileSummary();

	// 生成各网格居民健康状况统计表
	Map<String, Object> generateGridHealthStatusStats();

	// 生成健康报告生成与查看情况统计表
	Map<String, Object> generateReportGenerationAndViewStats();

	// 生成重点健康问题分布与管控效果对比分析表
	Map<String, Object> generateKeyHealthIssueAnalysis();

	// 获取居民健康报告列表
	List<Map<String, Object>> getResidentHealthReports(Long residentId);

	// 获取居民历史健康信息
	Map<String, Object> getResidentHistoricalHealthInfo(Long residentId);

	// 获取居民疫苗接种记录
	List<Map<String, Object>> getResidentVaccinationRecords(Long residentId);
}