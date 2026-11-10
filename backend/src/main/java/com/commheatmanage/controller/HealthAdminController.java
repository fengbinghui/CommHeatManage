package com.commheatmanage.controller;

import com.commheatmanage.entity.Resident;
import com.commheatmanage.service.ResidentService;
import com.commheatmanage.dto.*;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/health")
public class HealthAdminController {

	private final ResidentService residentService;

	public HealthAdminController(ResidentService residentService) {
		this.residentService = residentService;
	}

	// 按状态搜索居民
	@GetMapping("/residents")
	public ResponseEntity<List<Resident>> getResidentsByStatus(@RequestParam(required = false) String status) {
		List<Resident> residents;
		if (status != null && !status.isEmpty()) {
			residents = getResidentsByStatusInternal(status);
		} else {
			residents = residentService.searchResidents(null, null, null);
		}
		return ResponseEntity.ok(residents);
	}

	// 冻结居民档案
	@PutMapping("/resident/{id}/freeze")
	public ResponseEntity<?> freezeResident(@PathVariable Long id, @RequestParam(required = false) String reason) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		Resident resident = residentService.updateResidentStatus(id, "FROZEN", reason, username);
		return ResponseEntity.ok(resident);
	}

	// 注销居民档案
	@PutMapping("/resident/{id}/cancel")
	public ResponseEntity<?> cancelResident(@PathVariable Long id, @RequestParam(required = false) String reason) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		Resident resident = residentService.updateResidentStatus(id, "CANCELLED", reason, username);
		return ResponseEntity.ok(resident);
	}

	// 激活居民档案
	@PutMapping("/resident/{id}/activate")
	public ResponseEntity<?> activateResident(@PathVariable Long id, @RequestParam(required = false) String reason) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		Resident resident = residentService.updateResidentStatus(id, "NORMAL", reason, username);
		return ResponseEntity.ok(resident);
	}

	private List<Resident> getResidentsByStatusInternal(String status) {
		// 通过数据库查询按状态筛选居民
		List<Resident> allResidents = residentService.searchResidents(null, null, null);
		return allResidents.stream()
				.filter(resident -> status != null && status.equals(resident.getStatus()))
				.collect(Collectors.toList());
	}
}