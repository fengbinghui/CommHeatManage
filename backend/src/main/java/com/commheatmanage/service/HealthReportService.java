package com.commheatmanage.service;

import com.commheatmanage.entity.HealthReport;
import java.util.List;

public interface HealthReportService {
    HealthReport generateReport(Long residentId, String title, String content, String reportType, String generatedBy);

    HealthReport generateReport(Long residentId, String title, String content,
            com.commheatmanage.entity.ReportType reportType, String generatedBy);

    HealthReport generateReport(Long residentId, String title, String content);

    HealthReport getReport(Long id);

    HealthReport archiveReport(Long id, String archivedBy);

    HealthReport markReportAsViewed(Long id, String viewedBy);

    // 分页获取居民的所有健康报告
    com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getResidentReports(Long residentId, int page, int size);

    // 分页获取居民指定类型的健康报告
    com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getResidentReportsByType(Long residentId, String reportType, int page, int size);

    // 分页获取所有健康报告（管理员用）
    com.baomidou.mybatisplus.core.metadata.IPage<HealthReport> getAllReports(int page, int size);
}
