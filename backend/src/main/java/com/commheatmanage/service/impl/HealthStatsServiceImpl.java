package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.mapper.HealthReportMapper;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.service.HealthStatsService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class HealthStatsServiceImpl implements HealthStatsService {

    private final ResidentMapper residentMapper;
    private final HealthReportMapper healthReportMapper;

    public HealthStatsServiceImpl(ResidentMapper residentMapper, HealthReportMapper healthReportMapper) {
        this.residentMapper = residentMapper;
        this.healthReportMapper = healthReportMapper;
    }

    @Override
    public Map<String, Object> getOverviewStats() {
        Map<String, Object> out = new LinkedHashMap<>();
        long totalResidents = residentMapper.selectCount(null);
        long totalReports = healthReportMapper.selectCount(null);
        QueryWrapper<HealthReport> archivedQw = new QueryWrapper<>();
        archivedQw.eq("archived", 1);
        long archivedReports = healthReportMapper.selectCount(archivedQw);

        out.put("totalResidents", totalResidents);
        out.put("totalReports", totalReports);
        out.put("archivedReports", archivedReports);

        // Age groups
        Map<String, Long> ageGroups = new LinkedHashMap<>();
        ageGroups.put("0-17", residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 0, 17)));
        ageGroups.put("18-35", residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 18, 35)));
        ageGroups.put("36-60", residentMapper.selectCount(new QueryWrapper<Resident>().between("age", 36, 60)));
        ageGroups.put("60+", residentMapper.selectCount(new QueryWrapper<Resident>().ge("age", 61)));
        out.put("ageGroups", ageGroups);

        return out;
    }

    @Override
    public Map<String, Object> getResidentStatusStats() {
        Map<String, Object> out = new LinkedHashMap<>();

        // 统计各种居民状态的数量
        QueryWrapper<Resident> normalQw = new QueryWrapper<>();
        normalQw.eq("status", "NORMAL");
        out.put("normal", residentMapper.selectCount(normalQw));

        QueryWrapper<Resident> pendingQw = new QueryWrapper<>();
        pendingQw.eq("status", "PENDING_UPDATE");
        out.put("pendingUpdate", residentMapper.selectCount(pendingQw));

        QueryWrapper<Resident> frozenQw = new QueryWrapper<>();
        frozenQw.eq("status", "FROZEN");
        out.put("frozen", residentMapper.selectCount(frozenQw));

        QueryWrapper<Resident> cancelledQw = new QueryWrapper<>();
        cancelledQw.eq("status", "CANCELLED");
        out.put("cancelled", residentMapper.selectCount(cancelledQw));

        return out;
    }

    @Override
    public Map<String, Object> getReportTypeStats() {
        Map<String, Object> out = new LinkedHashMap<>();

        // 统计各种报告类型的数量
        QueryWrapper<HealthReport> generalQw = new QueryWrapper<>();
        generalQw.eq("report_type", "GENERAL");
        out.put("general", healthReportMapper.selectCount(generalQw));

        QueryWrapper<HealthReport> specialQw = new QueryWrapper<>();
        specialQw.eq("report_type", "SPECIAL");
        out.put("special", healthReportMapper.selectCount(specialQw));

        // 统计查看状态
        QueryWrapper<HealthReport> viewedQw = new QueryWrapper<>();
        viewedQw.eq("viewed", 1);
        out.put("viewed", healthReportMapper.selectCount(viewedQw));

        QueryWrapper<HealthReport> unviewedQw = new QueryWrapper<>();
        unviewedQw.eq("viewed", 0);
        out.put("unviewed", healthReportMapper.selectCount(unviewedQw));

        // 统计归档状态
        QueryWrapper<HealthReport> archivedQw = new QueryWrapper<>();
        archivedQw.eq("archived", 1);
        out.put("archived", healthReportMapper.selectCount(archivedQw));

        QueryWrapper<HealthReport> unarchivedQw = new QueryWrapper<>();
        unarchivedQw.eq("archived", 0);
        out.put("unarchived", healthReportMapper.selectCount(unarchivedQw));

        return out;
    }
}
