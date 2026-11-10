package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthDataArchive;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.mapper.HealthDataArchiveMapper;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.service.HealthDataArchiveService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HealthDataArchiveServiceImpl implements HealthDataArchiveService {

	private static final Logger logger = LoggerFactory.getLogger(HealthDataArchiveServiceImpl.class);

	private final HealthDataArchiveMapper healthDataArchiveMapper;
	private final HealthReportMapper healthReportMapper;

	public HealthDataArchiveServiceImpl(HealthDataArchiveMapper healthDataArchiveMapper,
			HealthReportMapper healthReportMapper) {
		this.healthDataArchiveMapper = healthDataArchiveMapper;
		this.healthReportMapper = healthReportMapper;
	}

	@Override
	@Transactional
	public HealthDataArchive archiveHealthData(String tableName, Long recordId, String performedBy, String reason,
			String originalData) {
		HealthDataArchive archive = new HealthDataArchive();
		archive.setTableName(tableName);
		archive.setRecordId(recordId);
		archive.setAction("ARCHIVE");
		archive.setPerformedBy(performedBy);
		archive.setPerformedAt(LocalDateTime.now());
		archive.setReason(reason);
		archive.setOriginalData(originalData);

		healthDataArchiveMapper.insert(archive);
		logger.info("归档数据写入成功: tableName={}, recordId={}, action=ARCHIVE, performedBy={}", tableName, recordId,
				performedBy);
		return archive;
	}

	@Override
	@Transactional
	public HealthDataArchive rejectHealthData(String tableName, Long recordId, String performedBy, String reason,
			String originalData) {
		HealthDataArchive archive = new HealthDataArchive();
		archive.setTableName(tableName);
		archive.setRecordId(recordId);
		archive.setAction("REJECT");
		archive.setPerformedBy(performedBy);
		archive.setPerformedAt(LocalDateTime.now());
		archive.setReason(reason);
		archive.setOriginalData(originalData);

		healthDataArchiveMapper.insert(archive);
		return archive;
	}

	@Override
	public List<HealthDataArchive> getArchivedDataByTable(String tableName) {
		QueryWrapper<HealthDataArchive> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("table_name", tableName).eq("action", "ARCHIVE");
		return healthDataArchiveMapper.selectList(queryWrapper);
	}

	@Override
	public List<HealthDataArchive> getArchivedData() {
		QueryWrapper<HealthDataArchive> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("action", "ARCHIVE");
		List<HealthDataArchive> result = healthDataArchiveMapper.selectList(queryWrapper);
		logger.info("查询归档数据: 找到{}条记录", result.size());
		return result;
	}

	@Override
	public List<HealthDataArchive> getRejectedData() {
		QueryWrapper<HealthDataArchive> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("action", "REJECT");
		return healthDataArchiveMapper.selectList(queryWrapper);
	}

	@Override
	public List<HealthDataArchive> getArchivedDataByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
		QueryWrapper<HealthDataArchive> queryWrapper = new QueryWrapper<>();
		queryWrapper.between("performed_at", startDate, endDate);
		return healthDataArchiveMapper.selectList(queryWrapper);
	}

	@Override
	public HealthDataArchive getArchiveRecord(Long id) {
		return healthDataArchiveMapper.selectById(id);
	}

	@Override
	@Transactional
	public boolean deleteArchiveRecord(Long id, String performedBy) {
		HealthDataArchive archive = healthDataArchiveMapper.selectById(id);
		if (archive == null) {
			logger.warn("恢复失败: 归档记录不存在, archiveId={}", id);
			return false;
		}

		// 如果是health_report表的归档记录，需要恢复原始报告的archived字段
		if ("health_report".equals(archive.getTableName())) {
			HealthReport report = healthReportMapper.selectById(archive.getRecordId());
			if (report != null) {
				report.setArchived(false);
				report.setArchivedAt(null);
				report.setArchivedBy(null);
				healthReportMapper.updateById(report);
				logger.info("已恢复健康报告的归档状态: reportId={}, performedBy={}", archive.getRecordId(),
						performedBy);
			} else {
				logger.warn("恢复归档状态失败: 报告不存在, reportId={}", archive.getRecordId());
			}
		}

		// 删除归档记录
		int result = healthDataArchiveMapper.deleteById(id);

		if (result > 0) {
			logger.info("归档记录已删除: archiveId={}, tableName={}, recordId={}, performedBy={}, action={}",
					id, archive.getTableName(), archive.getRecordId(), performedBy, archive.getAction());
			return true;
		}

		logger.warn("恢复操作执行失败: archiveId={}, performedBy={}", id, performedBy);
		return false;
	}

	@Override
	@Transactional
	public boolean permanentlyDeleteArchiveRecord(Long id, String performedBy) {
		HealthDataArchive archive = healthDataArchiveMapper.selectById(id);
		if (archive == null) {
			logger.warn("永久删除失败: 归档记录不存在, archiveId={}", id);
			return false;
		}

		// 直接删除归档记录，不恢复原始数据
		int result = healthDataArchiveMapper.deleteById(id);

		if (result > 0) {
			logger.info("归档记录已永久删除: archiveId={}, tableName={}, recordId={}, performedBy={}, action={}",
					id, archive.getTableName(), archive.getRecordId(), performedBy, archive.getAction());
			return true;
		}

		logger.warn("永久删除操作执行失败: archiveId={}, performedBy={}", id, performedBy);
		return false;
	}
}