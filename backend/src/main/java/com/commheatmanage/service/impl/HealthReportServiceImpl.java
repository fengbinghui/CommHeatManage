package com.commheatmanage.service.impl;

import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.service.HealthReportService;
import com.commheatmanage.service.HealthDataArchiveService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.HashMap;

@Service
public class HealthReportServiceImpl implements HealthReportService {

    private static final Logger logger = LoggerFactory.getLogger(HealthReportServiceImpl.class);

    private final HealthReportMapper healthReportMapper;
    private final HealthDataArchiveService healthDataArchiveService;
    private final ObjectMapper objectMapper;

    public HealthReportServiceImpl(HealthReportMapper healthReportMapper,
            HealthDataArchiveService healthDataArchiveService) {
        this.healthReportMapper = healthReportMapper;
        this.healthDataArchiveService = healthDataArchiveService;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    @Transactional
    public HealthReport generateReport(Long residentId, String title, String content, String reportType,
            String generatedBy) {
        HealthReport report = new HealthReport();
        report.setResidentId(residentId);
        report.setTitle(title);
        report.setContent(content);
        report.setReportType(reportType != null ? reportType : "GENERAL");
        report.setGeneratedBy(generatedBy);
        report.setGeneratedAt(LocalDateTime.now());
        report.setViewed(false);
        report.setArchived(false);
        healthReportMapper.insert(report);
        logger.info("生成健康报告: residentId={}, type={}, generatedBy={}", residentId, reportType, generatedBy);
        return report;
    }

    @Override
    @Transactional
    public HealthReport generateReport(Long residentId, String title, String content,
            com.commheatmanage.entity.ReportType reportType, String generatedBy) {
        String reportTypeStr = reportType != null ? reportType.name() : "GENERAL";
        return generateReport(residentId, title, content, reportTypeStr, generatedBy);
    }

    @Override
    @Transactional
    public HealthReport generateReport(Long residentId, String title, String content) {
        return generateReport(residentId, title, content, "GENERAL", null);
    }

    @Override
    public HealthReport getReport(Long id) {
        return healthReportMapper.selectById(id);
    }

    @Override
    @Transactional
    public HealthReport archiveReport(Long id, String archivedBy) {
        HealthReport report = healthReportMapper.selectById(id);
        if (report == null) {
            logger.warn("归档报告失败: 报告不存在, reportId={}", id);
            throw new IllegalArgumentException("Report not found: " + id);
        }
        report.setArchived(true);
        report.setArchivedAt(LocalDateTime.now());
        report.setArchivedBy(archivedBy);
        healthReportMapper.updateById(report);

        // 将归档记录写入 health_data_archive 表
        try {
            HashMap<String, Object> originalData = new HashMap<>();
            originalData.put("id", report.getId());
            originalData.put("title", report.getTitle());
            originalData.put("content", report.getContent());
            originalData.put("reportType", report.getReportType());
            originalData.put("generatedBy", report.getGeneratedBy());
            originalData.put("residentId", report.getResidentId());

            String originalDataJson = objectMapper.writeValueAsString(originalData);
            healthDataArchiveService.archiveHealthData(
                    "health_report",
                    id,
                    archivedBy,
                    "健康报告已归档",
                    originalDataJson);
        } catch (Exception e) {
            logger.warn("记录归档数据失败: reportId={}", id, e);
        }

        logger.info("报告已归档: reportId={}, archivedBy={}", id, archivedBy);
        return report;
    }

    @Override
    @Transactional
    public HealthReport markReportAsViewed(Long id, String viewedBy) {
        HealthReport report = healthReportMapper.selectById(id);
        if (report == null) {
            logger.warn("标记报告已阅读失败: 报告不存在, reportId={}", id);
            throw new IllegalArgumentException("Report not found: " + id);
        }
        report.setViewed(true);
        report.setViewedAt(LocalDateTime.now());
        report.setViewedBy(viewedBy);
        healthReportMapper.updateById(report);
        logger.info("报告已标记为已阅读: reportId={}, viewedBy={}", id, viewedBy);
        return report;
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getResidentReports(Long residentId, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthReport> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<HealthReport> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.orderByDesc("generated_at");
        return healthReportMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getResidentReportsByType(Long residentId, String reportType, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthReport> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<HealthReport> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("resident_id", residentId);
        queryWrapper.eq("report_type", reportType);
        queryWrapper.orderByDesc("generated_at");
        return healthReportMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getAllReports(int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<HealthReport> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<HealthReport> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.orderByDesc("generated_at");
        return healthReportMapper.selectPage(pageParam, queryWrapper);
    }
}
