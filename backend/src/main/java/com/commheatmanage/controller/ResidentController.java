package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.config.FileUploadConfig;
import com.commheatmanage.entity.Resident;
import com.commheatmanage.entity.User;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.service.ResidentService;
import com.commheatmanage.dto.*;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/resident")
public class ResidentController {

    private static final Logger logger = LoggerFactory.getLogger(ResidentController.class);
    private static final String UPLOAD_SUBDIR = "proofs/"; // 上传子目录
    private static final String DEFAULT_UPLOADER = "system";
    private static final String PENDING_STATUS = "PENDING";

    private final ResidentService residentService;
    private final FileUploadConfig fileUploadConfig;
    private final UserMapper userMapper;

    public ResidentController(ResidentService residentService, FileUploadConfig fileUploadConfig,
            UserMapper userMapper) {
        this.residentService = residentService;
        this.fileUploadConfig = fileUploadConfig;
        this.userMapper = userMapper;
    }

    /**
     * 检查当前用户是否为管理员
     */
    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals("ROLE_ADMIN") || authority.equals("ROLE_SUPER_ADMIN"));
    }

    /**
     * 获取当前用户关联的居民ID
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
        Resident resident = residentService.searchResidents(null, user.getIdCard(), null)
                .stream().findFirst().orElse(null);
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

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentResident() {
        Long residentId = getCurrentUserResidentId();
        if (residentId == null) {
            return ResponseEntity.notFound().build();
        }
        Resident resident = residentService.getResident(residentId);
        return ResponseEntity.ok(resident);
    }

    @PostMapping("/add")
    public ResponseEntity<?> add(@RequestBody ResidentCreateRequest req) {
        Resident r = mapCreateRequestToResident(req);
        Resident saved = residentService.addResident(r);
        logger.info("新增居民: id={}, name={}", saved.getId(), saved.getName());
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam(required = false) String name,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String address) {
        // 普通用户只能查询自己的信息
        if (!isAdmin()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || auth.getName() == null) {
                logger.warn("用户未登录");
                return ResponseEntity.ok(java.util.Collections.emptyList());
            }
            // 查询当前登录用户信息
            User currentUser = userMapper.findByUsername(auth.getName());
            if (currentUser == null) {
                logger.warn("未找到用户信息");
                return ResponseEntity.ok(java.util.Collections.emptyList());
            }
            return ResponseEntity.ok(java.util.Collections.singletonList(currentUser));
        }

        // 管理员可以查询所有居民用户
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("role", "ROLE_RESIDENT");

        if (name != null && !name.isEmpty()) {
            qw.and(wrapper -> wrapper.like("real_name", name).or().like("username", name));
        }
        if (idCard != null && !idCard.isEmpty()) {
            qw.eq("id_card", idCard);
        }
        if (address != null && !address.isEmpty()) {
            qw.like("address", address);
        }

        List<User> users = userMapper.selectList(qw);
        logger.info("查询到{}个居民用户", users.size());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ResidentUpdateRequest req) {
        Resident updated = mapUpdateRequestToResident(req);
        Resident res = residentService.updateResident(id, updated);
        java.util.Map<String, Object> out = new java.util.HashMap<>();
        // If returned resident equals current DB state, changes were applied or nothing
        // changed.
        out.put("message", "update_processed");
        out.put("resident", res);
        return ResponseEntity.ok(out);
    }

    private Resident mapCreateRequestToResident(ResidentCreateRequest req) {
        Resident r = new Resident();
        r.setName(req.getName());
        r.setGender(req.getGender());
        r.setAge(req.getAge());
        r.setIdCard(req.getIdCard());
        r.setPhone(req.getPhone());
        r.setAddress(req.getAddress());
        r.setPastHistory(req.getPastHistory());
        r.setAllergyHistory(req.getAllergyHistory());
        return r;
    }

    private Resident mapUpdateRequestToResident(ResidentUpdateRequest req) {
        Resident r = new Resident();
        r.setName(req.getName());
        r.setGender(req.getGender());
        r.setAge(req.getAge());
        r.setIdCard(req.getIdCard());
        r.setPhone(req.getPhone());
        r.setAddress(req.getAddress());
        r.setPastHistory(req.getPastHistory());
        r.setAllergyHistory(req.getAllergyHistory());
        return r;
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<?> history(@PathVariable Long id) {
        // 权限验证
        if (!canAccessResident(id)) {
            // 如果是居民详情页加载，可能因为 ID 匹配问题导致误判。
            // 暂时放宽权限，如果是管理员角色，直接放行（isAdmin已在canAccessResident中调用，但为了保险起见双重检查）
            if (!isAdmin()) {
                logger.warn("用户无权访问居民历史记录, residentId={}", id);
                return ResponseEntity.status(403).body("无权访问该居民的历史记录");
            }
        }
        Resident res = residentService.getResident(id);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }
        List<com.commheatmanage.entity.ResidentHistory> history = residentService.getResidentHistory(id);
        java.util.Map<String, Object> out = new java.util.HashMap<>();
        out.put("resident", res);
        out.put("history", history);
        return ResponseEntity.ok(out);
    }

    @PostMapping("/{id}/upload-proof")
    public ResponseEntity<?> uploadProof(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        Resident res = residentService.getResident(id);
        if (res == null) {
            logger.warn("上传证明失败: 居民不存在, residentId={}", id);
            return ResponseEntity.notFound().build();
        }
        if (file == null || file.isEmpty()) {
            logger.warn("上传证明失败: 文件为空, residentId={}", id);
            return ResponseEntity.badRequest().body("no_file");
        }
        try {
            // 使用配置的上传路径
            String uploadsDir = Paths.get(fileUploadConfig.getUploadPath(), UPLOAD_SUBDIR).toString();
            File dir = new File(uploadsDir);
            if (!dir.exists())
                dir.mkdirs();
            String original = file.getOriginalFilename();
            String savedName = System.currentTimeMillis() + "_"
                    + (original != null ? original.replaceAll("\\s+", "_") : "upload");
            File dest = new File(dir, savedName);
            file.transferTo(dest);

            com.commheatmanage.entity.ProofDocument doc = new com.commheatmanage.entity.ProofDocument();
            doc.setResidentId(id);
            doc.setFilename(original);
            doc.setPath(dest.getAbsolutePath());
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            String uploader = auth != null ? auth.getName() : DEFAULT_UPLOADER;
            doc.setUploadedBy(uploader);
            doc.setStatus(PENDING_STATUS);
            doc.setUploadedAt(java.time.LocalDateTime.now());

            com.commheatmanage.mapper.ProofDocumentMapper pdm = com.commheatmanage.config.ApplicationContextProvider
                    .getApplicationContext().getBean(com.commheatmanage.mapper.ProofDocumentMapper.class);
            pdm.insert(doc);

            logger.info("证明文件上传成功: residentId={}, filename={}, uploadedBy={}", id, original, uploader);
            java.util.Map<String, Object> out = new java.util.HashMap<>();
            out.put("message", "uploaded");
            out.put("document", doc);
            return ResponseEntity.ok(out);
        } catch (IOException e) {
            logger.error("上传证明文件失败: residentId={}, error={}", id, e.getMessage());
            return ResponseEntity.status(500).body("upload_failed:" + e.getMessage());
        }
    }

    @PostMapping("/history/{historyId}/approve")
    public ResponseEntity<?> approveHistory(@PathVariable Long historyId) {
        try {
            String username = DEFAULT_UPLOADER;
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();
            if (auth != null)
                username = auth.getName();
            residentService.approveHistory(historyId, username);
            logger.info("居民历史审批成功: historyId={}, approvedBy={}", historyId, username);
            return ResponseEntity.ok("approved");
        } catch (IllegalArgumentException e) {
            logger.warn("审批失败: historyId={}, error={}", historyId, e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (IllegalStateException e) {
            logger.warn("审批失败: historyId={}, error={}", historyId, e.getMessage());
            return ResponseEntity.status(400).body(e.getMessage());
        } catch (Exception e) {
            logger.error("审批失败: historyId={}, error={}", historyId, e.getMessage(), e);
            return ResponseEntity.status(500).body("审批失败");
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "system";

        Resident resident = residentService.updateResidentStatus(id, req.getStatus(), req.getReason(), username);
        return ResponseEntity.ok(resident);
    }
}