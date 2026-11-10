package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.User;
import com.commheatmanage.entity.UserRole;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.security.JwtUtil;
import com.commheatmanage.service.UserService;
import com.commheatmanage.dto.*;
import com.commheatmanage.dto.*;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.commheatmanage.util.IdCardValidator;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/user")
public class AuthController {

	private final UserMapper userMapper;
	private final JwtUtil jwtUtil;
	private final UserService userService;
	private final PasswordEncoder passwordEncoder;

	public AuthController(UserMapper userMapper, JwtUtil jwtUtil, UserService userService,
			PasswordEncoder passwordEncoder) {
		this.userMapper = userMapper;
		this.jwtUtil = jwtUtil;
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * 检查当前用户是否为管理员（包括普通管理员和超级管理员）
	 * 
	 * @param username 用户名
	 * @return true 如果用户是ROLE_ADMIN或ROLE_SUPER_ADMIN，false 否则
	 */
	private boolean isAdmin(String username) {
		if (username == null) {
			return false;
		}
		QueryWrapper<User> qw = new QueryWrapper<>();
		qw.eq("username", username);
		User user = userMapper.selectOne(qw);
		return user != null && user.getRole() != null
				&& (UserRole.ROLE_ADMIN.name().equals(user.getRole())
						|| UserRole.ROLE_SUPER_ADMIN.name().equals(user.getRole()));
	}

	/**
	 * 检查当前用户是否为超级管理员
	 * 
	 * @param username 用户名
	 * @return true 如果用户是ROLE_SUPER_ADMIN，false 否则
	 */
	private boolean isSuperAdmin(String username) {
		if (username == null) {
			return false;
		}
		QueryWrapper<User> qw = new QueryWrapper<>();
		qw.eq("username", username);
		User user = userMapper.selectOne(qw);
		return user != null && UserRole.ROLE_SUPER_ADMIN.name().equals(user.getRole());
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
		// 使用UserService进行用户注册，包含验证逻辑
		try {
			User user = new User();
			user.setUsername(req.getUsername());
			user.setPassword(req.getPassword());
			user.setPhone(req.getPhone());
			user.setIdCard(req.getIdCard());

			User registeredUser = userService.registerUser(user);
			return ResponseEntity.ok("registered_pending");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@PostMapping("/send-verification-code")
	public ResponseEntity<?> sendVerificationCode(@RequestParam String phone) {
		boolean success = userService.sendVerificationCode(phone);
		if (success) {
			return ResponseEntity.ok("验证码已发送");
		} else {
			return ResponseEntity.badRequest().body("手机号格式不正确");
		}
	}

	@PostMapping("/verify-code")
	public ResponseEntity<?> verifyCode(@RequestParam String phone, @RequestParam String code) {
		boolean isValid = userService.verifyCode(phone, code);
		if (isValid) {
			return ResponseEntity.ok("验证成功");
		} else {
			return ResponseEntity.badRequest().body("验证码错误或已过期");
		}
	}

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest req) {
		try {
			// 验证输入参数
			if (req.getUsername() == null || req.getPhone() == null || req.getIdCard() == null
					|| req.getNewPassword() == null) {
				return ResponseEntity.badRequest().body("参数不完整");
			}

			// 调用服务层重置密码
			userService.resetPassword(req.getUsername(), req.getPhone(), req.getIdCard(), req.getNewPassword());

			return ResponseEntity.ok("密码重置成功");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest req) {
		// 先通过用户名查找
		User user = userService.findByUsername(req.getUsername());
		if (user == null) {
			// 如果用户名没找到，尝试手机号
			user = userService.findByPhone(req.getUsername());
		}
		if (user == null) {
			// 如果手机号也没找到，尝试身份证号
			user = userService.findByIdCard(req.getUsername());
		}

		if (user == null) {
			return ResponseEntity.status(401).body("invalid credentials");
		}

		// 调试日志：输出数据库中的密码格式
		System.out.println("=== 登录调试信息 ===");
		System.out.println("用户名: " + user.getUsername());
		System.out.println("数据库密码长度: " + (user.getPassword() != null ? user.getPassword().length() : "null"));
		System.out.println("数据库密码前10位: "
				+ (user.getPassword() != null && user.getPassword().length() >= 10 ? user.getPassword().substring(0, 10)
						: user.getPassword()));
		System.out.println("输入密码: " + req.getPassword());
		System.out.println("===================");

		// 验证密码
		if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
			return ResponseEntity.status(401).body("invalid credentials");
		}

		// 检查账户是否激活
		if (user.getActive() == null || !user.getActive()) {
			return ResponseEntity.status(403).body("account_not_active");
		}

		// 生成token并返回
		String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
		return ResponseEntity.ok(new TokenResponse(token, user.getRole()));
	}

	@PostMapping("/approve/{id}")
	public ResponseEntity<?> approveUser(@PathVariable Long id) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String caller = auth != null ? auth.getName() : null;
		if (!isAdmin(caller)) {
			return ResponseEntity.status(403).body("forbidden");
		}
		User updatedUser = userService.updateActiveStatus(id, true);
		if (updatedUser == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok("activated");
	}

	@PostMapping("/deactivate/{id}")
	public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String caller = auth != null ? auth.getName() : null;
		if (!isAdmin(caller)) {
			return ResponseEntity.status(403).body("forbidden");
		}
		User updatedUser = userService.updateActiveStatus(id, false);
		if (updatedUser == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok("deactivated");
	}

	@GetMapping("/users")
	public ResponseEntity<?> getAllUsers() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String caller = auth != null ? auth.getName() : null;
		if (!isAdmin(caller)) {
			return ResponseEntity.status(403).body("forbidden");
		}
		return ResponseEntity.ok(userService.getAllUsers());
	}

	@PostMapping("/create-admin")
	public ResponseEntity<?> createAdmin(@RequestBody CreateAdminRequest req) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String caller = auth != null ? auth.getName() : null;
		if (!isSuperAdmin(caller)) {
			return ResponseEntity.status(403).body("forbidden");
		}
		// 验证输入参数
		if (req.getUsername() == null || req.getPassword() == null || req.getRole() == null) {
			return ResponseEntity.badRequest().body("参数不完整");
		}
		// 验证角色是否为管理员角色
		if (!UserRole.ROLE_ADMIN.name().equals(req.getRole())
				&& !UserRole.ROLE_SUPER_ADMIN.name().equals(req.getRole())) {
			return ResponseEntity.badRequest().body("角色必须是管理员或超级管理员");
		}
		// 检查用户名是否已存在
		User existingUser = userMapper.findByUsername(req.getUsername());
		if (existingUser != null) {
			return ResponseEntity.badRequest().body("用户名已存在");
		}
		// 创建新管理员
		User newUser = new User();
		newUser.setUsername(req.getUsername());
		newUser.setPassword(passwordEncoder.encode(req.getPassword()));
		newUser.setRole(req.getRole());
		newUser.setPhone(req.getPhone());
		newUser.setIdCard(req.getIdCard());
		newUser.setActive(true); // 管理员账号默认激活
		userMapper.insert(newUser);
		return ResponseEntity.ok("管理员创建成功");
	}

	/**
	 * 获取当前登录用户信息
	 * 所有已认证用户都可以访问
	 */
	@GetMapping("/profile")
	public ResponseEntity<?> getUserProfile() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null) {
			return ResponseEntity.status(401).body("未登录");
		}

		String username = auth.getName();
		User user = userService.findByUsername(username);
		if (user == null) {
			return ResponseEntity.status(404).body("用户不存在");
		}

		// 构建用户信息响应（不包含密码）
		UserProfileResponse profile = new UserProfileResponse();
		profile.setId(user.getId());
		profile.setUsername(user.getUsername());
		profile.setRole(user.getRole());
		profile.setPhone(user.getPhone());
		profile.setIdCard(user.getIdCard());
		profile.setRealName(user.getRealName());
		profile.setAddress(user.getAddress());
		profile.setActive(user.getActive());
		profile.setEmailVerified(user.getEmailVerified());
		profile.setCreatedAt(user.getCreatedAt());
		profile.setLastLoginAt(user.getLastLoginAt());

		return ResponseEntity.ok(profile);
	}

	@Data
	static class RegisterRequest {
		private String username;
		private String password;
		private String phone;
		private String idCard;
	}

	@Data
	static class LoginRequest {
		private String username;
		private String password;
	}

	@Data
	static class TokenResponse {
		private String token;
		private String role;

		public TokenResponse(String token, String role) {
			this.token = token;
			this.role = role;
		}
	}

	@Data
	static class CreateAdminRequest {
		private String username;
		private String password;
		private String role;
		private String phone;
		private String idCard;
	}

	@Data
	static class UserProfileResponse {
		private Long id;
		private String username;
		private String role;
		private String phone;
		private String idCard;
		private String realName;
		private String address;
		private Boolean active;
		private Boolean emailVerified;
		private LocalDateTime createdAt;
		private LocalDateTime lastLoginAt;
	}

	@Data
	static class ResetPasswordRequest {
		private String username;
		private String phone;
		private String idCard;
		private String newPassword;
	}
}
