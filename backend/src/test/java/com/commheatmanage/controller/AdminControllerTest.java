package com.commheatmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.User;
import com.commheatmanage.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminControllerTest extends BaseTest {

	@Mock
	private UserMapper userMapper;

	@Mock
	private com.commheatmanage.service.UserService userService;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private AdminController adminController;

	@Test
	void testCreateAdmin() {
		// 模拟用户不存在
		when(userMapper.selectCount(any(QueryWrapper.class))).thenReturn(0L);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

		AdminController.AdminCreateRequest request = new AdminController.AdminCreateRequest();
		request.setUsername("adminuser");
		request.setPassword("password123");
		request.setPhone("13800138000");
		request.setIdCard("123456789012345678");
		request.setRole("ROLE_ADMIN");

		ResponseEntity<?> response = adminController.createAdmin(request);

		assertEquals(200, response.getStatusCodeValue());
		assertTrue(response.getBody() instanceof User);
		verify(userMapper, times(1)).selectCount(any(QueryWrapper.class));
		verify(userMapper, times(1)).insert(any(User.class));
	}

	@Test
	void testCreateAdminUserAlreadyExists() {
		// 模拟用户已存在
		when(userMapper.selectCount(any(QueryWrapper.class))).thenReturn(1L);

		AdminController.AdminCreateRequest request = new AdminController.AdminCreateRequest();
		request.setUsername("adminuser");
		request.setPassword("password123");
		request.setPhone("13800138000");
		request.setIdCard("123456789012345678");

		ResponseEntity<?> response = adminController.createAdmin(request);

		assertEquals(400, response.getStatusCodeValue());
		assertEquals("User already exists", response.getBody());
		verify(userMapper, times(1)).selectCount(any(QueryWrapper.class));
		verify(userMapper, never()).insert(any(User.class));
	}

	@Test
	void testDisableUser() {
		User user = createDefaultUser();
		user.setId(1L);
		user.setActive(true);

		when(userMapper.selectById(1L)).thenReturn(user);

		ResponseEntity<?> response = adminController.disableUser(1L);

		assertEquals(200, response.getStatusCodeValue());
		assertEquals("disabled", response.getBody());
		verify(userMapper, times(1)).selectById(1L);
		verify(userMapper, times(1)).updateById(any(User.class));
	}

	@Test
	void testDisableUserNotFound() {
		when(userMapper.selectById(999L)).thenReturn(null);

		ResponseEntity<?> response = adminController.disableUser(999L);

		assertEquals(404, response.getStatusCodeValue());
		verify(userMapper, times(1)).selectById(999L);
		verify(userMapper, never()).updateById(any(User.class));
	}

	@Test
	void testEnableUser() {
		User user = createDefaultUser();
		user.setId(1L);
		user.setActive(false);

		when(userMapper.selectById(1L)).thenReturn(user);

		ResponseEntity<?> response = adminController.enableUser(1L);

		assertEquals(200, response.getStatusCodeValue());
		assertEquals("enabled", response.getBody());
		verify(userMapper, times(1)).selectById(1L);
		verify(userMapper, times(1)).updateById(any(User.class));
	}

	@Test
	void testEnableUserNotFound() {
		when(userMapper.selectById(999L)).thenReturn(null);

		ResponseEntity<?> response = adminController.enableUser(999L);

		assertEquals(404, response.getStatusCodeValue());
		verify(userMapper, times(1)).selectById(999L);
		verify(userMapper, never()).updateById(any(User.class));
	}

	@Test
	void testEnableUserAlreadyEnabled() {
		User user = createDefaultUser();
		user.setId(1L);
		user.setActive(true);

		when(userMapper.selectById(1L)).thenReturn(user);

		ResponseEntity<?> response = adminController.enableUser(1L);

		assertEquals(400, response.getStatusCodeValue());
		assertTrue(response.getBody().toString().contains("already enabled"));
		verify(userMapper, times(1)).selectById(1L);
		verify(userMapper, never()).updateById(any(User.class));
	}

	@Test
	void testDisableUserAlreadyDisabled() {
		User user = createDefaultUser();
		user.setId(1L);
		user.setActive(false);

		when(userMapper.selectById(1L)).thenReturn(user);

		ResponseEntity<?> response = adminController.disableUser(1L);

		assertEquals(400, response.getStatusCodeValue());
		assertTrue(response.getBody().toString().contains("already disabled"));
		verify(userMapper, times(1)).selectById(1L);
		verify(userMapper, never()).updateById(any(User.class));
	}

	@Test
	void testUpdateRole() {
		User user = createDefaultUser();
		user.setId(1L);
		user.setRole("ROLE_USER");

		when(userMapper.selectById(1L)).thenReturn(user);

		AdminController.RoleUpdateRequest request = new AdminController.RoleUpdateRequest();
		request.setRole("ROLE_ADMIN");

		ResponseEntity<?> response = adminController.updateRole(1L, request);

		assertEquals(200, response.getStatusCodeValue());
		assertTrue(response.getBody() instanceof User);
		verify(userMapper, times(1)).selectById(1L);
		verify(userMapper, times(1)).updateById(any(User.class));
	}

	@Test
	void testUpdateRoleUserNotFound() {
		when(userMapper.selectById(999L)).thenReturn(null);

		AdminController.RoleUpdateRequest request = new AdminController.RoleUpdateRequest();
		request.setRole("ROLE_ADMIN");

		ResponseEntity<?> response = adminController.updateRole(999L, request);

		assertEquals(404, response.getStatusCodeValue());
		verify(userMapper, times(1)).selectById(999L);
		verify(userMapper, never()).updateById(any(User.class));
	}
}