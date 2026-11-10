package com.commheatmanage.service;

import com.commheatmanage.entity.User;
import java.util.List;

public interface UserService {
	User registerUser(User user);

	User findByUsername(String username);

	User findByPhone(String phone);

	User findByIdCard(String idCard);

	User login(String username, String password);

	User updateActiveStatus(Long id, Boolean active);

	List<User> getAllUsers();

	User getUserById(Long id);

	User updateUser(User user);

	void deleteUser(Long id);

	boolean validateIdCard(String idCard);

	boolean validatePhone(String phone);

	boolean sendVerificationCode(String phone);

	boolean verifyCode(String phone, String code);

	void updateLastLoginTime(Long id);

	User findByEmail(String email);

	User updateEmailVerified(Long id, Boolean verified);

	List<User> getPendingUsers();

	User resetPassword(String username, String phone, String idCard, String newPassword);
}