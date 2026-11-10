package com.commheatmanage.controller;

import com.commheatmanage.service.HealthStatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health-data")
public class StatsController {

    private final HealthStatsService healthStatsService;

    public StatsController(HealthStatsService healthStatsService) {
        this.healthStatsService = healthStatsService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> statistics() {
        return ResponseEntity.ok(healthStatsService.getOverviewStats());
    }

    @GetMapping("/resident-status")
    public ResponseEntity<?> residentStatusStats() {
        return ResponseEntity.ok(healthStatsService.getResidentStatusStats());
    }

    @GetMapping("/report-type")
    public ResponseEntity<?> reportTypeStats() {
        return ResponseEntity.ok(healthStatsService.getReportTypeStats());
    }
}
