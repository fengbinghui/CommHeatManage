package com.commheatmanage.service;

import com.commheatmanage.entity.HealthDataArchive;
import java.util.List;

public interface HealthDataArchiveService {
	HealthDataArchive archiveHealthData(String tableName, Long recordId, String performedBy, String reason,
			String originalData);

	HealthDataArchive rejectHealthData(String tableName, Long recordId, String performedBy, String reason,
			String originalData);

	List<HealthDataArchive> getArchivedDataByTable(String tableName);

	List<HealthDataArchive> getArchivedData();

	List<HealthDataArchive> getRejectedData();

	List<HealthDataArchive> getArchivedDataByDateRange(java.time.LocalDateTime startDate,
			java.time.LocalDateTime endDate);

	HealthDataArchive getArchiveRecord(Long id);

	/**
	 * 删除/恢复归档记录
	 * 将已归档或已拒绝的数据记录从health_data_archive表中删除
	 * 
	 * @param id          归档记录ID
	 * @param performedBy 执行恢复操作的人员
	 * @return 是否删除成功
	 */
	boolean deleteArchiveRecord(Long id, String performedBy);

	/**
	 * 永久删除归档记录
	 * 从health_data_archive表中永久删除归档记录,不恢复原数据
	 * 
	 * @param id          归档记录ID
	 * @param performedBy 执行删除操作的人员
	 * @return 是否删除成功
	 */
	boolean permanentlyDeleteArchiveRecord(Long id, String performedBy);
}