package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.HealthNotification;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.mapper.HealthNotificationMapper;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.service.AdvancedHealthStatsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdvancedHealthStatsServiceImpl implements AdvancedHealthStatsService {

	private final ResidentMapper residentMapper;
	private final HealthReportMapper healthReportMapper;
	private final HealthNotificationMapper healthNotificationMapper;

	public AdvancedHealthStatsServiceImpl(ResidentMapper residentMapper,
			HealthReportMapper healthReportMapper,
			HealthNotificationMapper healthNotificationMapper) {
		this.residentMapper = residentMapper;
		this.healthReportMapper = healthReportMapper;
		this.healthNotificationMapper = healthNotificationMapper;
	}

	@Override
	public Map<String, Object> getHealthStatsByAgeGroup(String ageGroup) {
		Map<String, Object> result = new HashMap<>();

		QueryWrapper<Resident> queryWrapper = new QueryWrapper<>();

		switch (ageGroup) {
			case "0-17":
				queryWrapper.between("age", 0, 17);
				break;
			case "18-35":
				queryWrapper.between("age", 18, 35);
				break;
			case "36-60":
				queryWrapper.between("age", 36, 60);
				break;
			case "60+":
				queryWrapper.ge("age", 61);
				break;
			default:
				queryWrapper.isNotNull("id"); // 所有年龄组
		}

		long total = residentMapper.selectCount(queryWrapper);

		// 计算健康报告数量 - 优化为SQL聚合查询
		long reportCount = 0;
		switch (ageGroup) {
			case "0-17":
				reportCount = residentMapper.countReportsByAgeRange(0, 17);
				break;
			case "18-35":
				reportCount = residentMapper.countReportsByAgeRange(18, 35);
				break;
			case "36-60":
				reportCount = residentMapper.countReportsByAgeRange(36, 60);
				break;
			case "60+":
				reportCount = residentMapper.countReportsByMinAge(61);
				break;
			default:
				reportCount = healthReportMapper.selectCount(null);
		}

		// 返回图表格式数据 - 确保数据非空且有效
		List<String> xAxisData = new ArrayList<>();
		List<Long> seriesData = new ArrayList<>();
		if (total > 0 || reportCount > 0) {
			xAxisData = Arrays.asList("居民总数", "报告数量");
			seriesData = Arrays.asList(total, reportCount);
		}

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("total", total);
		result.put("reportCount", reportCount);

		return result;
	}

	@Override
	public Map<String, Object> getHealthStatsByIssueType(String issueType) {
		Map<String, Object> result = new HashMap<>();

		QueryWrapper<HealthReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("report_type", issueType);

		List<HealthReport> reports = healthReportMapper.selectList(queryWrapper);
		long total = reports.size();

		// 按查看状态统计
		long viewedCount = reports.stream().filter(HealthReport::getViewed).count();
		long unviewedCount = total - viewedCount;

		// 返回图表格式数据 - 确保数据非空且有效
		List<String> xAxisData = new ArrayList<>();
		List<Long> seriesData = new ArrayList<>();
		if (total > 0) {
			xAxisData = Arrays.asList("已查看", "未查看");
			seriesData = Arrays.asList(viewedCount, unviewedCount);
		}

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("total", total);
		result.put("viewedCount", viewedCount);
		result.put("unviewedCount", unviewedCount);

		return result;
	}

	@Override
	public Map<String, Object> getHealthStatsByDateRange(LocalDate startDate, LocalDate endDate) {
		Map<String, Object> result = new HashMap<>();

		QueryWrapper<HealthReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.between("generated_at", startDate.atStartOfDay(), endDate.atTime(23, 59, 59));

		List<HealthReport> reports = healthReportMapper.selectList(queryWrapper);
		result.put("total", (long) reports.size());

		// 统计不同类型报告的数量，返回图表数据格式
		Map<String, Long> reportTypeStats = new HashMap<>();
		for (HealthReport report : reports) {
			String type = report.getReportType();
			reportTypeStats.put(type, reportTypeStats.getOrDefault(type, 0L) + 1);
		}

		// 确保数据非空且有效
		List<String> xAxisData = new ArrayList<>(reportTypeStats.keySet());
		List<Long> seriesData = new ArrayList<>(reportTypeStats.values());

		// 过滤掉null值，确保只有有效的数据
		xAxisData = xAxisData.stream()
				.filter(x -> x != null && !x.isEmpty())
				.collect(java.util.stream.Collectors.toList());
		seriesData = seriesData.stream()
				.filter(s -> s != null && s > 0)
				.collect(java.util.stream.Collectors.toList());

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("reportTypeStats", reportTypeStats);

		return result;
	}

	@Override
	public Map<String, Object> getHealthArchiveStats() {
		Map<String, Object> result = new HashMap<>();
		// 统计报告的归档状态
		QueryWrapper<HealthReport> archivedQuery = new QueryWrapper<>();
		archivedQuery.eq("archived", true);
		long archivedCount = healthReportMapper.selectCount(archivedQuery);

		QueryWrapper<HealthReport> totalQuery = new QueryWrapper<>();
		long totalCount = healthReportMapper.selectCount(totalQuery);

		long unarchivedCount = totalCount - archivedCount;

		// 统一格式：返回图表数据 - 确保有效
		List<String> xAxisData = new ArrayList<>();
		List<Long> seriesData = new ArrayList<>();
		if (totalCount > 0) {
			xAxisData = Arrays.asList("已归档", "待处理");
			seriesData = Arrays.asList(archivedCount, unarchivedCount);
		}

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);

		return result;
	}

	@Override
	public Map<String, Object> getHealthNotificationReachStats() {
		Map<String, Object> result = new HashMap<>();

		long totalNotifications = healthNotificationMapper.selectCount(null);
		// 计算已发布的通知（未撤销的）
		QueryWrapper<HealthNotification> publishedQuery = new QueryWrapper<>();
		publishedQuery.eq("is_revoked", false);
		long publishedCount = healthNotificationMapper.selectCount(publishedQuery);

		// 计算已撤销的通知
		long revokedCount = totalNotifications - publishedCount;

		// 获取所有居民数量作为通知触达的参考基数
		long totalResidents = residentMapper.selectCount(null);
		// 估计触达率：已发布通知数 * 居民总数
		long estimatedReach = publishedCount * totalResidents;

		// 统一格式：返回图表数据 - 确保有效
		List<String> xAxisData = new ArrayList<>();
		List<Long> seriesData = new ArrayList<>();
		if (totalNotifications > 0) {
			xAxisData = Arrays.asList("已发布", "已撤销");
			seriesData = Arrays.asList(publishedCount, revokedCount);
		}

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("totalNotifications", totalNotifications);
		result.put("publishedCount", publishedCount);
		result.put("estimatedReach", estimatedReach);
		result.put("estimatedReachPerNotification", totalResidents);

		return result;
	}

	@Override
	public Map<String, Object> getPastHistoryDistribution() {
		Map<String, Object> result = new HashMap<>();

		QueryWrapper<Resident> queryWrapper = new QueryWrapper<>();
		queryWrapper.isNotNull("past_history")
				.and(wrapper -> wrapper.ne("past_history", "").ne("past_history", "null"));

		List<Resident> residents = residentMapper.selectList(queryWrapper);

		// 统计不同病史类型
		Map<String, Long> historyStats = new HashMap<>();
		for (Resident resident : residents) {
			String pastHistory = resident.getPastHistory();
			if (pastHistory != null && !pastHistory.trim().isEmpty()) {
				// 简单统计，实际应用中可能需要更复杂的解析
				String[] histories = pastHistory.split("[,，]");
				for (String history : histories) {
					String cleanHistory = history.trim();
					if (!cleanHistory.isEmpty()) {
						historyStats.put(cleanHistory, historyStats.getOrDefault(cleanHistory, 0L) + 1);
					}
				}
			}
		}

		// 统一格式：返回图表数据 - 确保有效
		List<String> xAxisData = new ArrayList<>(historyStats.keySet());
		List<Long> seriesData = new ArrayList<>(historyStats.values());

		// 过滤掉null值，确保只有有效的数据
		xAxisData = xAxisData.stream()
				.filter(x -> x != null && !x.isEmpty())
				.collect(java.util.stream.Collectors.toList());
		seriesData = seriesData.stream()
				.filter(s -> s != null && s > 0)
				.collect(java.util.stream.Collectors.toList());

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("distribution", historyStats);
		result.put("totalWithHistory", (long) residents.size());

		return result;
	}

	@Override
	public Map<String, Object> getAbnormalIndicatorStats() {
		Map<String, Object> result = new HashMap<>();

		// 从健康报告内容中统计异常指标
		List<HealthReport> allReports = healthReportMapper.selectList(null);

		Map<String, Long> abnormalIndicators = new HashMap<>();
		long totalAbnormalCount = 0;

		for (HealthReport report : allReports) {
			String content = report.getContent();
			if (content != null) {
				// 根据报告内容中的关键字统计异常指标
				if (content.contains("血压异常") || content.contains("血压偏高") || content.contains("高血压")) {
					abnormalIndicators.put("血压异常", abnormalIndicators.getOrDefault("血压异常", 0L) + 1);
					totalAbnormalCount++;
				}
				if (content.contains("血糖异常") || content.contains("血糖偏高") || content.contains("糖尿病")) {
					abnormalIndicators.put("血糖异常", abnormalIndicators.getOrDefault("血糖异常", 0L) + 1);
					totalAbnormalCount++;
				}
				if (content.contains("胆固醇异常") || content.contains("血脂") || content.contains("高血脂")) {
					abnormalIndicators.put("胆固醇异常", abnormalIndicators.getOrDefault("胆固醇异常", 0L) + 1);
					totalAbnormalCount++;
				}
				if (content.contains("贫血") || content.contains("血红蛋白低")) {
					abnormalIndicators.put("贫血", abnormalIndicators.getOrDefault("贫血", 0L) + 1);
					totalAbnormalCount++;
				}
				if (content.contains("异常") && !abnormalIndicators.keySet().stream().anyMatch(content::contains)) {
					abnormalIndicators.put("其他异常", abnormalIndicators.getOrDefault("其他异常", 0L) + 1);
					totalAbnormalCount++;
				}
			}
		}

		// 统一格式：返回图表数据 - 确保有效
		List<String> xAxisData = new ArrayList<>(abnormalIndicators.keySet());
		List<Long> seriesData = new ArrayList<>(abnormalIndicators.values());

		// 过滤掉null值，确保只有有效的数据
		xAxisData = xAxisData.stream()
				.filter(x -> x != null && !x.isEmpty())
				.collect(java.util.stream.Collectors.toList());
		seriesData = seriesData.stream()
				.filter(s -> s != null && s > 0)
				.collect(java.util.stream.Collectors.toList());

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("abnormalIndicators", abnormalIndicators);
		result.put("totalCount", totalAbnormalCount);

		return result;
	}

	@Override
	public Map<String, Object> generateCommunityHealthProfileSummary() {
		Map<String, Object> result = new HashMap<>();

		long totalResidents = residentMapper.selectCount(null);
		long totalReports = healthReportMapper.selectCount(null);

		// 按状态统计居民
		Map<String, Object> residentStatusStats = new HashMap<>();
		long normalCount = residentMapper.selectCount(new QueryWrapper<Resident>().eq("status", "NORMAL"));
		long frozenCount = residentMapper.selectCount(new QueryWrapper<Resident>().eq("status", "FROZEN"));
		long cancelledCount = residentMapper.selectCount(new QueryWrapper<Resident>().eq("status", "CANCELLED"));
		long pendingUpdateCount = residentMapper
				.selectCount(new QueryWrapper<Resident>().eq("status", "PENDING_UPDATE"));

		residentStatusStats.put("normal", normalCount);
		residentStatusStats.put("frozen", frozenCount);
		residentStatusStats.put("cancelled", cancelledCount);
		residentStatusStats.put("pendingUpdate", pendingUpdateCount);

		// 按年龄组统计
		Map<String, Object> ageGroupStats = new HashMap<>();
		long age0to17 = residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 0, 17));
		long age18to35 = residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 18, 35));
		long age36to60 = residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 36, 60));
		long age60plus = residentMapper.selectCount(new QueryWrapper<Resident>().ge("age", 61));

		ageGroupStats.put("0-17", age0to17);
		ageGroupStats.put("18-35", age18to35);
		ageGroupStats.put("36-60", age36to60);
		ageGroupStats.put("60+", age60plus);

		// 统一格式：返回图表数据（按状态分类）- 确保有效
		List<String> xAxisData = new ArrayList<>();
		List<Long> seriesData = new ArrayList<>();
		if (totalResidents > 0) {
			xAxisData = Arrays.asList("正常", "冻结", "取消", "待更新");
			seriesData = Arrays.asList(normalCount, frozenCount, cancelledCount, pendingUpdateCount);
		}

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("totalResidents", totalResidents);
		result.put("totalReports", totalReports);
		result.put("residentStatusStats", residentStatusStats);
		result.put("ageGroupStats", ageGroupStats);

		return result;
	}

	@Override
	public Map<String, Object> generateGridHealthStatusStats() {
		Map<String, Object> result = new HashMap<>();

		// 按地址（网格）统计健康状况
		// 这里我们按地址的前几个字符作为网格标识
		List<Resident> allResidents = residentMapper.selectList(null);

		Map<String, Map<String, Object>> gridStats = new HashMap<>();
		Map<String, Long> gridReportCounts = new LinkedHashMap<>();

		for (Resident resident : allResidents) {
			String address = resident.getAddress();
			if (address != null && !address.trim().isEmpty()) {
				// 使用地址的前几个字符作为网格标识
				String grid = address.substring(0, Math.min(4, address.length()));

				gridStats.computeIfAbsent(grid, k -> new HashMap<>());
				Map<String, Object> gridStat = gridStats.get(grid);

				// 初始化网格统计
				if (!gridStat.containsKey("total")) {
					gridStat.put("total", 0L);
					gridStat.put("withReports", 0L);
					gridStat.put("normal", 0L);
					gridStat.put("frozen", 0L);
					gridStat.put("cancelled", 0L);
					gridReportCounts.put(grid, 0L);
				}

				// 更新网格统计
				gridStat.put("total", (Long) gridStat.get("total") + 1);

				switch (resident.getStatus()) {
					case "NORMAL":
						gridStat.put("normal", (Long) gridStat.get("normal") + 1);
						break;
					case "FROZEN":
						gridStat.put("frozen", (Long) gridStat.get("frozen") + 1);
						break;
					case "CANCELLED":
						gridStat.put("cancelled", (Long) gridStat.get("cancelled") + 1);
						break;
				}

				// 检查该居民是否有健康报告
				QueryWrapper<HealthReport> reportQuery = new QueryWrapper<>();
				reportQuery.eq("resident_id", resident.getId());
				long reportCount = healthReportMapper.selectCount(reportQuery);
				if (reportCount > 0) {
					gridStat.put("withReports", (Long) gridStat.get("withReports") + 1);
					gridReportCounts.put(grid, gridReportCounts.get(grid) + reportCount);
				}
			}
		}

		// 统一格式：返回图表数据（按网格的报告数）
		List<String> xAxisData = new ArrayList<>(gridReportCounts.keySet());
		List<Long> seriesData = new ArrayList<>(gridReportCounts.values());

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("gridStats", gridStats);
		result.put("totalGrids", (long) gridStats.size());

		return result;
	}

	@Override
	public Map<String, Object> generateReportGenerationAndViewStats() {
		Map<String, Object> result = new HashMap<>();

		long totalReports = healthReportMapper.selectCount(null);

		// 按查看状态统计
		QueryWrapper<HealthReport> viewedQuery = new QueryWrapper<>();
		viewedQuery.eq("viewed", true);
		long viewedCount = healthReportMapper.selectCount(viewedQuery);

		QueryWrapper<HealthReport> unviewedQuery = new QueryWrapper<>();
		unviewedQuery.eq("viewed", false);
		long unviewedCount = healthReportMapper.selectCount(unviewedQuery);

		// 按报告类型统计
		long generalCount = healthReportMapper
				.selectCount(new QueryWrapper<HealthReport>().eq("report_type", "GENERAL"));
		long specialCount = healthReportMapper
				.selectCount(new QueryWrapper<HealthReport>().eq("report_type", "SPECIAL"));

		Map<String, Object> typeStats = new HashMap<>();
		typeStats.put("GENERAL", generalCount);
		typeStats.put("SPECIAL", specialCount);

		// 按月份统计生成数量
		Map<String, Object> monthlyStats = new HashMap<>();
		// 这里可以进一步细化按月份统计，但为简化，我们只返回总数

		// 统一格式：返回图表数据（按查看状态）
		List<String> xAxisData = Arrays.asList("已查看", "未查看");
		List<Long> seriesData = Arrays.asList(viewedCount, unviewedCount);

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);
		result.put("totalReports", totalReports);
		result.put("viewedCount", viewedCount);
		result.put("unviewedCount", unviewedCount);
		result.put("viewedRate", totalReports > 0 ? (double) viewedCount / totalReports * 100 : 0.0);
		result.put("typeStats", typeStats);
		result.put("monthlyStats", monthlyStats);

		return result;
	}

	@Override
	public Map<String, Object> generateKeyHealthIssueAnalysis() {
		Map<String, Object> result = new HashMap<>();

		// 统计重点健康问题，如高血压、糖尿病等
		Map<String, Object> keyIssues = new HashMap<>();

		// 这里我们通过分析健康报告内容来识别重点健康问题
		List<HealthReport> allReports = healthReportMapper.selectList(null);

		Map<String, Long> issueCounts = new LinkedHashMap<>();
		long totalReportsCount = allReports.size();

		for (HealthReport report : allReports) {
			String content = report.getContent();
			if (content != null) {
				// 简单的关键词匹配，实际应用中可能需要更复杂的自然语言处理
				if (content.toLowerCase().contains("高血压") || content.toLowerCase().contains("hypertension")) {
					issueCounts.put("高血压", issueCounts.getOrDefault("高血压", 0L) + 1);
				}
				if (content.toLowerCase().contains("糖尿病") || content.toLowerCase().contains("diabetes")) {
					issueCounts.put("糖尿病", issueCounts.getOrDefault("糖尿病", 0L) + 1);
				}
				if (content.toLowerCase().contains("心脏病") || content.toLowerCase().contains("heart")) {
					issueCounts.put("心脏病", issueCounts.getOrDefault("心脏病", 0L) + 1);
				}
				if (content.toLowerCase().contains("高血脂") || content.toLowerCase().contains("cholesterol")) {
					issueCounts.put("高血脂", issueCounts.getOrDefault("高血脂", 0L) + 1);
				}
			}
		}

		keyIssues.put("issueCounts", issueCounts);
		keyIssues.put("totalCount", totalReportsCount);

		result.put("keyHealthIssues", keyIssues);

		// 统一格式：返回图表数据
		List<String> xAxisData = new ArrayList<>(issueCounts.keySet());
		List<Long> seriesData = new ArrayList<>(issueCounts.values());

		result.put("xAxisData", xAxisData);
		result.put("seriesData", seriesData);

		// 计算实际的管控效果分析
		Map<String, Object> controlEffectiveness = new HashMap<>();

		// 计算已查看的报告数量（表示进行了健康管理）
		QueryWrapper<HealthReport> viewedQuery = new QueryWrapper<>();
		viewedQuery.eq("viewed", true);
		long viewedCount = healthReportMapper.selectCount(viewedQuery);

		// 计算管控率 = 已查看且提及该疾病的报告数 / 总报告数
		if (issueCounts.containsKey("高血压") && totalReportsCount > 0) {
			double hypertensionRate = (issueCounts.get("高血压") * 100.0) / totalReportsCount;
			controlEffectiveness.put("高血压患者比率", String.format("%.2f%%", hypertensionRate));
		}

		if (issueCounts.containsKey("糖尿病") && totalReportsCount > 0) {
			double diabetesRate = (issueCounts.get("糖尿病") * 100.0) / totalReportsCount;
			controlEffectiveness.put("糖尿病患者比率", String.format("%.2f%%", diabetesRate));
		}

		// 计算总体健康改善率 = 已查看的报告数 / 总报告数
		if (totalReportsCount > 0) {
			double overallImproveRate = (viewedCount * 100.0) / totalReportsCount;
			controlEffectiveness.put("总体健康管理率", String.format("%.2f%%", overallImproveRate));
		} else {
			controlEffectiveness.put("总体健康管理率", "0.00%");
		}

		result.put("controlEffectiveness", controlEffectiveness);

		return result;
	}

	@Override
	public List<Map<String, Object>> getResidentHealthReports(Long residentId) {
		QueryWrapper<HealthReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("resident_id", residentId).orderByDesc("generated_at");

		List<HealthReport> reports = healthReportMapper.selectList(queryWrapper);
		List<Map<String, Object>> result = new ArrayList<>();

		for (HealthReport report : reports) {
			Map<String, Object> reportMap = new HashMap<>();
			reportMap.put("id", report.getId());
			reportMap.put("title", report.getTitle());
			reportMap.put("content", report.getContent());
			reportMap.put("reportType", report.getReportType());
			reportMap.put("generatedAt", report.getGeneratedAt());
			reportMap.put("viewed", report.getViewed());
			reportMap.put("viewedAt", report.getViewedAt());
			reportMap.put("generatedBy", report.getGeneratedBy());
			result.add(reportMap);
		}

		return result;
	}

	@Override
	public Map<String, Object> getResidentHistoricalHealthInfo(Long residentId) {
		Map<String, Object> result = new HashMap<>();

		Resident resident = residentMapper.selectById(residentId);
		if (resident != null) {
			result.put("id", resident.getId());
			result.put("name", resident.getName());
			result.put("age", resident.getAge());
			result.put("gender", resident.getGender());
			result.put("pastHistory", resident.getPastHistory());
			result.put("allergyHistory", resident.getAllergyHistory());
			result.put("address", resident.getAddress());
			result.put("createdAt", LocalDateTime.now());

			// 添加健康报告统计信息
			QueryWrapper<HealthReport> reportQuery = new QueryWrapper<>();
			reportQuery.eq("resident_id", residentId);
			long reportCount = healthReportMapper.selectCount(reportQuery);
			result.put("reportCount", reportCount);
		}

		return result;
	}

	@Override
	public List<Map<String, Object>> getResidentVaccinationRecords(Long residentId) {
		// 在当前实现中，疫苗接种记录可能包含在健康报告中
		// 这里我们返回与疫苗接种相关的健康报告
		List<Map<String, Object>> result = new ArrayList<>();

		QueryWrapper<HealthReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("resident_id", residentId)
				.and(wrapper -> wrapper.like("content", "疫苗").or().like("content", "vaccination").or().like("content",
						"接种"))
				.orderByDesc("generated_at");

		List<HealthReport> reports = healthReportMapper.selectList(queryWrapper);

		for (HealthReport report : reports) {
			Map<String, Object> record = new HashMap<>();
			record.put("id", report.getId());
			record.put("title", report.getTitle());
			record.put("content", report.getContent());
			record.put("generatedAt", report.getGeneratedAt());
			record.put("generatedBy", report.getGeneratedBy());
			result.add(record);
		}

		return result;
	}
}