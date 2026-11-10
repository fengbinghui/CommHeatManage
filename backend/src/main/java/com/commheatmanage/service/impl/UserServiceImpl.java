package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.User;
import com.commheatmanage.entity.UserRole;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.service.UserService;
import com.commheatmanage.service.VerificationCodeService;
import com.commheatmanage.util.IdCardValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

	private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final VerificationCodeService verificationCodeService;

	public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder,
			VerificationCodeService verificationCodeService) {
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
		this.verificationCodeService = verificationCodeService;
	}

	@Override
	public User registerUser(User user) {
		// 验证身份证号
		if (!validateIdCard(user.getIdCard())) {
			logger.warn("注册失败: 身份证号格式不正确 - {}", user.getIdCard());
			throw new IllegalArgumentException("身份证号格式不正确");
		}

		// 验证手机号
		if (!validatePhone(user.getPhone())) {
			logger.warn("注册失败: 手机号格式不正确 - {}", user.getPhone());
			throw new IllegalArgumentException("手机号格式不正确");
		}

		// 检查身份证号是否已存在
		User existingUserByIdCard = userMapper.findByIdCard(user.getIdCard());
		if (existingUserByIdCard != null) {
			logger.warn("注册失败: 该身份证号已注册 - {}", user.getIdCard());
			throw new IllegalArgumentException("该身份证号已注册");
		}

		// 检查手机号是否已存在
		User existingUserByPhone = userMapper.findByPhone(user.getPhone());
		if (existingUserByPhone != null) {
			logger.warn("注册失败: 该手机号已注册 - {}", user.getPhone());
			throw new IllegalArgumentException("该手机号已注册");
		}

		// 检查用户名是否已存在
		User existingUserByUsername = userMapper.findByUsername(user.getUsername());
		if (existingUserByUsername != null) {
			logger.warn("注册失败: 该用户名已存在 - {}", user.getUsername());
			throw new IllegalArgumentException("该用户名已存在");
		}

		// 设置默认角色为居民用户
		user.setRole(UserRole.ROLE_RESIDENT.name());
		// 设置默认为未激活状态，需要管理员审核
		user.setActive(false);
		// 加密密码
		user.setPassword(passwordEncoder.encode(user.getPassword()));

		userMapper.insert(user);
		logger.info("用户注册成功,等待审核: username={}, phone={}", user.getUsername(), user.getPhone());
		return user;
	}

	@Override
	public User findByUsername(String username) {
		return userMapper.findByUsername(username);
	}

	@Override
	public User findByPhone(String phone) {
		return userMapper.findByPhone(phone);
	}

	@Override
	public User findByIdCard(String idCard) {
		return userMapper.findByIdCard(idCard);
	}

	@Override
	public User login(String username, String password) {
		User user = userMapper.findByUsername(username);
		if (user == null) {
			user = userMapper.findByPhone(username); // 支持手机号登录
		}

		if (user != null && passwordEncoder.matches(password, user.getPassword()) && user.getActive()) {
			// 更新最后登录时间
			updateLastLoginTime(user.getId());
			logger.info("用户登录成功: username={}", user.getUsername());
			return user;
		}
		logger.warn("用户登录失败: username={}", username);
		return null;
	}

	@Override
	public User updateActiveStatus(Long id, Boolean active) {
		User user = userMapper.selectById(id);
		if (user != null) {
			user.setActive(active);
			userMapper.updateById(user);
			logger.info("用户激活状态更新: userId={}, active={}", id, active);
			return user;
		}
		logger.warn("更新用户激活状态失败: 用户不存在, userId={}", id);
		return null;
	}

	@Override
	public List<User> getAllUsers() {
		return userMapper.selectList(null);
	}

	@Override
	public User getUserById(Long id) {
		return userMapper.selectById(id);
	}

	@Override
	public User updateUser(User user) {
		userMapper.updateById(user);
		return user;
	}

	@Override
	public void deleteUser(Long id) {
		userMapper.deleteById(id);
	}

	@Override
	public boolean validateIdCard(String idCard) {
		return IdCardValidator.isValid(idCard);
	}

	@Override
	public boolean validatePhone(String phone) {
		return phone != null && phone.matches("^1[3-9]\\d{9}$");
	}

	@Override
	public boolean sendVerificationCode(String phone) {
		return verificationCodeService.sendVerificationCode(phone);
	}

	@Override
	public boolean verifyCode(String phone, String code) {
		return verificationCodeService.verifyCode(phone, code);
	}

	@Override
	public void updateLastLoginTime(Long id) {
		User user = userMapper.selectById(id);
		if (user != null) {
			user.setLastLoginAt(LocalDateTime.now());
			userMapper.updateLastLoginTime(id, user.getLastLoginAt());
		}
	}

	@Override
	public User findByEmail(String email) {
		// 这里假设User表中有一个email字段，如果没有，可以添加
		QueryWrapper<User> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("email", email);
		return userMapper.selectOne(queryWrapper);
	}

	@Override
	public User updateEmailVerified(Long id, Boolean verified) {
		User user = userMapper.selectById(id);
		if (user != null) {
			user.setEmailVerified(verified);
			userMapper.updateById(user);
			return user;
		}
		return null;
	}

	@Override
	public List<User> getPendingUsers() {
		QueryWrapper<User> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("active", false); // 获取未激活的用户（待审核）
		return userMapper.selectList(queryWrapper);
	}

	@Override
	public User resetPassword(String username, String phone, String idCard, String newPassword) {
		// 根据用户名查找用户
		User user = userMapper.findByUsername(username);

		// 验证用户是否存在
		if (user == null) {
			logger.warn("重置密码失败: 用户不存在 - username={}", username);
			throw new IllegalArgumentException("用户不存在");
		}

		// 验证手机号是否匹配
		if (!phone.equals(user.getPhone())) {
			logger.warn("重置密码失败: 手机号不匹配 - username={}, phone={}", username, phone);
			throw new IllegalArgumentException("手机号不匹配");
		}

		// 验证身份证号是否匹配
		if (!idCard.equals(user.getIdCard())) {
			logger.warn("重置密码失败: 身份证号不匹配 - username={}, idCard={}", username, idCard);
			throw new IllegalArgumentException("身份证号不匹配");
		}

		// 加密新密码
		String encodedPassword = passwordEncoder.encode(newPassword);

		// 更新密码
		userMapper.updatePassword(user.getId(), encodedPassword);

		logger.info("密码重置成功: username={}", username);

		// 返回更新后的用户信息
		user.setPassword(encodedPassword);
		return user;
	}
}