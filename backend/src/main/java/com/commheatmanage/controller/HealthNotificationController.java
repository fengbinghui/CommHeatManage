package com.commheatmanage.controller;

import com.commheatmanage.entity.HealthNotification;
import com.commheatmanage.service.HealthNotificationService;
import com.commheatmanage.dto.*;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/health-notification")
public class HealthNotificationController {

	private final HealthNotificationService healthNotificationService;

	public HealthNotificationController(HealthNotificationService healthNotificationService) {
		this.healthNotificationService = healthNotificationService;
	}

	/**
	 * 检查当前用户是否为管理员
	 */
	private boolean isAdmin() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			return false;
		}
		return auth.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_SUPER_ADMIN"));
	}

	@PostMapping("/create")
	public ResponseEntity<?> createNotification(@RequestBody CreateNotificationRequest request) {
		if (!isAdmin()) {
			return ResponseEntity.status(403).body("Admin access required");
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		HealthNotification notification = healthNotificationService.createNotification(
				request.getTitle(),
				request.getContent(),
				request.getEventTime(),
				request.getLocation(),
				username,
				request.getTargetAudience());

		return ResponseEntity.ok(notification);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getNotification(@PathVariable Long id) {
		HealthNotification notification = healthNotificationService.getNotification(id);
		if (notification == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(notification);
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> updateNotification(@PathVariable Long id, @RequestBody UpdateNotificationRequest request) {
		if (!isAdmin()) {
			return ResponseEntity.status(403).body("Admin access required");
		}
		HealthNotification notification = healthNotificationService.updateNotification(
				id,
				request.getTitle(),
				request.getContent(),
				request.getEventTime(),
				request.getLocation(),
				request.getTargetAudience());
		return ResponseEntity.ok(notification);
	}

	@PostMapping("/{id}/revoke")
	public ResponseEntity<?> revokeNotification(@PathVariable Long id) {
		if (!isAdmin()) {
			return ResponseEntity.status(403).body("Admin access required");
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth != null ? auth.getName() : "system";

		HealthNotification notification = healthNotificationService.revokeNotification(id, username);
		return ResponseEntity.ok(notification);
	}

	@PostMapping("/{id}/toggle-top")
	public ResponseEntity<?> toggleTop(@PathVariable Long id, @RequestBody ToggleTopRequest request) {
		if (!isAdmin()) {
			return ResponseEntity.status(403).body("Admin access required");
		}
		HealthNotification notification = healthNotificationService.toggleTopStatus(id, request.isTop);
		return ResponseEntity.ok(notification);
	}

	@GetMapping("/all")
	public ResponseEntity<?> getAllNotifications(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(healthNotificationService.getAllNotifications(page, size));
	}

	@GetMapping("/active")
	public ResponseEntity<?> getActiveNotifications(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(healthNotificationService.getActiveNotifications(page, size));
	}

	@GetMapping("/top")
	public ResponseEntity<?> getTopNotifications(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseEntity.ok(healthNotificationService.getTopNotifications(page, size));
	}
}