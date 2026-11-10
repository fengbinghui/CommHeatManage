package com.commheatmanage.controller;

import com.commheatmanage.entity.HealthDataArchive;
import com.commheatmanage.service.HealthDataArchiveService;
import com.commheatmanage.dto.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/health-data-archive")
public class HealthDataArchiveController {

	private final HealthDataArchiveService healthDataArchiveService;

	public HealthDataArchiveController(HealthDataArchiveService healthDataArchiveService) {
		this.healthDataArchiveService = healthDataArchiveService;
	}

	@PostMapping("/archive")
	public ResponseEntity<?> archiveHealthData(@RequestBody ArchiveRequest request) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		HealthDataArchive archive = healthDataArchiveService.archiveHealthData(
				request.getTableName(),
				request.getRecordId(),
				username,
				request.getReason(),
				request.getOriginalData());

		return ResponseEntity.ok(archive);
	}

	@PostMapping("/reject")
	public ResponseEntity<?> rejectHealthData(@RequestBody ArchiveRequest request) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		HealthDataArchive archive = healthDataArchiveService.rejectHealthData(
				request.getTableName(),
				request.getRecordId(),
				username,
				request.getReason(),
				request.getOriginalData());

		return ResponseEntity.ok(archive);
	}

	@GetMapping("/by-table/{tableName}")
	public ResponseEntity<List<HealthDataArchive>> getArchivedDataByTable(@PathVariable String tableName) {
		List<HealthDataArchive> archives = healthDataArchiveService.getArchivedDataByTable(tableName);
		return ResponseEntity.ok(archives);
	}

	@GetMapping("/archived")
	public ResponseEntity<List<HealthDataArchive>> getArchivedData() {
		List<HealthDataArchive> archives = healthDataArchiveService.getArchivedData();
		return ResponseEntity.ok(archives);
	}

	@GetMapping("/rejected")
	public ResponseEntity<List<HealthDataArchive>> getRejectedData() {
		List<HealthDataArchive> archives = healthDataArchiveService.getRejectedData();
		return ResponseEntity.ok(archives);
	}

	@GetMapping("/by-date-range")
	public ResponseEntity<List<HealthDataArchive>> getArchivedDataByDateRange(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
		List<HealthDataArchive> archives = healthDataArchiveService.getArchivedDataByDateRange(startDate, endDate);
		return ResponseEntity.ok(archives);
	}

	@GetMapping("/{id}")
	public ResponseEntity<HealthDataArchive> getArchiveRecord(@PathVariable Long id) {
		HealthDataArchive archive = healthDataArchiveService.getArchiveRecord(id);
		if (archive == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(archive);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> restoreArchiveRecord(@PathVariable Long id) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		boolean success = healthDataArchiveService.deleteArchiveRecord(id, username);
		if (success) {
			return ResponseEntity.ok(new RestoreResponse(true, "恢复成功"));
		} else {
			return ResponseEntity.badRequest().body(new RestoreResponse(false, "恢复失败: 记录不存在或操作失败"));
		}
	}

	@DeleteMapping("/permanent/{id}")
	public ResponseEntity<?> permanentlyDeleteArchiveRecord(@PathVariable Long id) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		boolean success = healthDataArchiveService.permanentlyDeleteArchiveRecord(id, username);
		if (success) {
			return ResponseEntity.ok(new DeleteResponse(true, "删除成功"));
		} else {
			return ResponseEntity.badRequest().body(new DeleteResponse(false, "删除失败: 记录不存在或操作失败"));
		}
	}
}