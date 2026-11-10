package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.User;
import com.commheatmanage.entity.UserRole;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.service.UserService;
import com.commheatmanage.dto.*;
import com.commheatmanage.dto.*;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserMapper userMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserMapper userMapper, UserService userService, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createAdmin(@RequestBody AdminCreateRequest req) {
        // only an authenticated admin should reach here due to SecurityConfig
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.eq("username", req.getUsername()).or().eq("id_card", req.getIdCard());
        if (userMapper.selectCount(qw) > 0) {
            return ResponseEntity.badRequest().body("User already exists");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setPhone(req.getPhone());
        u.setIdCard(req.getIdCard());
        u.setRole(req.getRole() == null ? "ROLE_ADMIN" : req.getRole());
        u.setActive(true);
        userMapper.insert(u);
        return ResponseEntity.ok(u);
    }

    private User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    private ResponseEntity<?> notFoundResponse() {
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/disable")
    public ResponseEntity<?> disableUser(@PathVariable Long id) {
        User u = getUserById(id);
        if (u == null)
            return notFoundResponse();
        // 检查用户是否已经禁用
        if (u.getActive() != null && !u.getActive()) {
            return ResponseEntity.badRequest().body("User is already disabled");
        }
        u.setActive(false);
        userMapper.updateById(u);
        return ResponseEntity.ok("disabled");
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<?> enableUser(@PathVariable Long id) {
        User u = getUserById(id);
        if (u == null)
            return notFoundResponse();
        // 检查用户是否已经启用
        if (u.getActive() != null && u.getActive()) {
            return ResponseEntity.badRequest().body("User is already enabled");
        }
        u.setActive(true);
        userMapper.updateById(u);
        return ResponseEntity.ok("enabled");
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestBody RoleUpdateRequest req) {
        User u = getUserById(id);
        if (u == null)
            return notFoundResponse();
        u.setRole(req.getRole());
        userMapper.updateById(u);
        return ResponseEntity.ok(u);
    }

    @GetMapping("/whoami")
    public ResponseEntity<?> whoami() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String username = auth.getName();
        if (username == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        // 通过用户名查询完整的用户信息
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        // 不返回密码
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest req) {
        // 获取当前认证的用户
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        // 从SecurityContextHolder获取用户名
        String username = auth.getName();
        if (username == null) {
            return ResponseEntity.status(401).body("Cannot identify user");
        }

        // 通过用户名查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        // 更新允许修改的字段
        if (req.getRealName() != null) {
            user.setRealName(req.getRealName());
        }
        if (req.getPhone() != null) {
            user.setPhone(req.getPhone());
        }
        if (req.getIdCard() != null) {
            user.setIdCard(req.getIdCard());
        }
        if (req.getAddress() != null) {
            user.setAddress(req.getAddress());
        }

        userMapper.updateById(user);
        // 不返回密码
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @Data
    static class AdminCreateRequest {
        private String username;
        private String password;
        private String phone;
        private String idCard;
        private String role;
    }

    @Data
    static class RoleUpdateRequest {
        private String role;
    }

    @Data
    static class ProfileUpdateRequest {
        private String realName;
        private String phone;
        private String idCard;
        private String address;
    }
}