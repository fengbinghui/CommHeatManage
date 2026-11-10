package com.commheatmanage.service;

public interface VerificationCodeService {
	/**
	 * 生成并保存验证码
	 */
	boolean sendVerificationCode(String phone);

	/**
	 * 验证验证码
	 */
	boolean verifyCode(String phone, String code);
}
