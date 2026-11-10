package com.commheatmanage.service;

import java.util.Map;

public interface HealthStatsService {
    Map<String, Object> getOverviewStats();

    Map<String, Object> getResidentStatusStats();

    Map<String, Object> getReportTypeStats();
}
