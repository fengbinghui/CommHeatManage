package com.commheatmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.entity.VerificationCode;
import com.commheatmanage.mapper.VerificationCodeMapper;
import com.commheatmanage.service.VerificationCodeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

	private static final Logger logger = LoggerFactory.getLogger(VerificationCodeServiceImpl.class);
	private final VerificationCodeMapper verificationCodeMapper;

	public VerificationCodeServiceImpl(VerificationCodeMapper verificationCodeMapper) {
		this.verificationCodeMapper = verificationCodeMapper;
	}

	@Override
	@Transactional
	public boolean sendVerificationCode(String phone) {
		if (!isValidPhone(phone)) {
			logger.warn("发送验证码失败: 手机号格式不正确 - {}", phone);
			return false;
		}

		String code = generateVerificationCode();
		LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(5);

		try {
			QueryWrapper<VerificationCode> qw = new QueryWrapper<>();
			qw.eq("phone", phone).and(w -> w.gt("expiry_time", LocalDateTime.now()));
			verificationCodeMapper.delete(qw);

			VerificationCode vc = new VerificationCode();
			vc.setPhone(phone);
			vc.setCode(code);
			vc.setExpiryTime(expiryTime);
			vc.setCreatedAt(LocalDateTime.now());
			vc.setUsed(false);
			verificationCodeMapper.insert(vc);

			logger.info("验证码已发送到 {}: {} (已持久化到数据库)", phone, code);
			return true;
		} catch (Exception e) {
			logger.error("保存验证码失败: phone={}, error={}", phone, e.getMessage());
			return false;
		}
	}

	@Override
	@Transactional
	public boolean verifyCode(String phone, String code) {
		try {
			QueryWrapper<VerificationCode> qw = new QueryWrapper<>();
			qw.eq("phone", phone)
					.eq("code", code)
					.eq("used", false)
					.gt("expiry_time", LocalDateTime.now());

			VerificationCode vc = verificationCodeMapper.selectOne(qw);

			if (vc == null) {
				logger.warn("验证码验证失败: phone={}", phone);
				return false;
			}

			vc.setUsed(true);
			verificationCodeMapper.updateById(vc);
			logger.info("验证码验证成功: phone={}", phone);
			return true;
		} catch (Exception e) {
			logger.error("验证码验证出错: phone={}, error={}", phone, e.getMessage());
			return false;
		}
	}

	private boolean isValidPhone(String phone) {
		return phone != null && phone.matches("^1[3-9]\\d{9}$");
	}

	private String generateVerificationCode() {
		Random random = new Random();
		int code = 100000 + random.nextInt(900000);
		return String.valueOf(code);
	}
}
