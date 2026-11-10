package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.HealthReport;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.User;
import com.commheatmanage.mapper.ResidentMapper;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.service.HealthReportService;
import com.commheatmanage.dto.GenerateReportRequest;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/health-report")
public class HealthReportController {

    private final HealthReportService healthReportService;
    private final UserMapper userMapper;
    private final ResidentMapper residentMapper;

    public HealthReportController(HealthReportService healthReportService, UserMapper userMapper,
            ResidentMapper residentMapper) {
        this.healthReportService = healthReportService;
        this.userMapper = userMapper;
        this.residentMapper = residentMapper;
    }

    /**
     * 检查当前用户是否为管理员
     */
    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            System.out.println("DEBUG: isAdmin check - auth is null or authorities is null");
            return false;
        }

        System.out.println("DEBUG: isAdmin check - user: " + auth.getName());
        System.out.println("DEBUG: isAdmin check - authorities: " + auth.getAuthorities());

        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_SUPER_ADMIN"));
    }

    /**
     * 获取当前用户关联的居民ID（通过身份证号匹配）
     */
    private Long getCurrentUserResidentId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return null;
        }
        User user = userMapper.findByUsername(auth.getName());
        if (user == null || user.getIdCard() == null) {
            return null;
        }

        // 通过身份证号查找对应的居民记录
        QueryWrapper<Resident> qw = new QueryWrapper<>();
        qw.eq("id_card", user.getIdCard());
        Resident resident = residentMapper.selectOne(qw);
        return resident != null ? resident.getId() : null;
    }

    /**
     * 验证用户是否有权限访问指定居民的数据
     */
    private boolean canAccessResident(Long residentId) {
        // 管理员可以访问所有数据
        if (isAdmin()) {
            return true;
        }
        // 普通用户只能访问自己的数据
        Long currentResidentId = getCurrentUserResidentId();
        return currentResidentId != null && currentResidentId.equals(residentId);
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody GenerateReportRequest req) {
        // 调试日志
        System.out.println("========== 健康报告生成请求 ==========");
        System.out.println("请求居民ID: " + req.getResidentId());

        // 验证请求参数
        if (req.getResidentId() == null) {
            return ResponseEntity.badRequest().body("居民ID不能为空");
        }
        if (req.getTitle() == null || req.getTitle().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("报告标题不能为空");
        }
        if (req.getContent() == null || req.getContent().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("报告内容不能为空");
        }

        // 权限验证：检查用户是否有权限为该居民生成报告
        if (!isAdmin()) {
            // 如果不是管理员，需要检查该居民是否属于当前用户
            Long currentResidentId = getCurrentUserResidentId();
            if (currentResidentId == null || !currentResidentId.equals(req.getResidentId())) {
                System.out.println("权限验证失败: 用户无权为居民ID " + req.getResidentId() + " 创建报告");
                return ResponseEntity.status(403).body("无权为该居民创建健康报告");
            }
        }
        // 管理员直接放行

        System.out.println("权限验证通过");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "system";
        String reportType = req.getReportType();
        if (reportType == null || reportType.isEmpty()) {
            reportType = "GENERAL";
        }
        try {
            HealthReport rep = healthReportService.generateReport(req.getResidentId(), req.getTitle(), req.getContent(),
                    reportType, username);
            return ResponseEntity.ok(rep);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            System.out.println("数据完整性违规: " + e.getMessage());
            if (e.getCause() instanceof java.sql.SQLIntegrityConstraintViolationException) {
                return ResponseEntity.status(400).body("无法创建报告: 关联的居民ID不存在或外键约束失败。请联系管理员修复数据库结构。");
            }
            return ResponseEntity.status(500).body("数据库错误: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("生成报告未知错误: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("生成报告失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        HealthReport rep = healthReportService.getReport(id);
        if (rep == null) {
            return ResponseEntity.notFound().build();
        }
        // 权限验证:检查用户是否有权限访问该报告
        if (!canAccessResident(rep.getResidentId())) {
            return ResponseEntity.status(403).body("无权访问该健康报告");
        }
        return ResponseEntity.ok(rep);
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<?> archive(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "system";
        HealthReport rep = healthReportService.archiveReport(id, username);
        return ResponseEntity.ok(rep);
    }

    @PostMapping("/{id}/mark-viewed")
    public ResponseEntity<?> markViewed(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "system";
        HealthReport rep = healthReportService.markReportAsViewed(id, username);
        return ResponseEntity.ok(rep);
    }

    @GetMapping("/resident/{residentId}")
    public ResponseEntity<?> getResidentReports(@PathVariable Long residentId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 权限验证:检查用户是否有权限访问该居民的报告
        if (!canAccessResident(residentId)) {
            return ResponseEntity.status(403).body("无权访问该居民的健康报告");
        }
        return ResponseEntity.ok(healthReportService.getResidentReports(residentId, page, size));
    }

    @GetMapping("/resident/{residentId}/type/{reportType}")
    public ResponseEntity<?> getResidentReportsByType(@PathVariable Long residentId,
            @PathVariable String reportType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 权限验证:检查用户是否有权限访问该居民的报告
        if (!canAccessResident(residentId)) {
            return ResponseEntity.status(403).body("无权访问该居民的健康报告");
        }
        return ResponseEntity.ok(healthReportService.getResidentReportsByType(residentId, reportType, page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllReports(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!isAdmin()) {
            return ResponseEntity.status(403).body("需要管理员权限");
        }
        return ResponseEntity.ok(healthReportService.getAllReports(page, size));
    }

}
