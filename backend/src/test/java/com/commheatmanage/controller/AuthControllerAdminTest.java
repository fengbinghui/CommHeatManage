package com.commheatmanage.controller;

import com.commheatmanage.entity.User;
import com.commheatmanage.entity.UserRole;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.security.JwtUtil;
import com.commheatmanage.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerAdminTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserMapper userMapper;

	@MockBean
	private JwtUtil jwtUtil;

	@MockBean
	private UserService userService;

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testCreateAdminBySuperAdminSuccess() throws Exception {
		User superAdminUser = new User();
		superAdminUser.setId(1L);
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);
		when(userMapper.findByUsername("newadmin")).thenReturn(null); // 新用户名不存在

		String requestBody = "{\n" +
				"  \"username\": \"newadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_ADMIN\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(content().string("管理员创建成功"));

		verify(userMapper, times(1)).insert(any(User.class));
	}

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testCreateSuperAdminBySuperAdminSuccess() throws Exception {
		User superAdminUser = new User();
		superAdminUser.setId(1L);
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);
		when(userMapper.findByUsername("newsuperadmin")).thenReturn(null); // 新用户名不存在

		String requestBody = "{\n" +
				"  \"username\": \"newsuperadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_SUPER_ADMIN\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(content().string("管理员创建成功"));

		verify(userMapper, times(1)).insert(any(User.class));
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testCreateAdminByRegularAdminForbidden() throws Exception {
		String requestBody = "{\n" +
				"  \"username\": \"newadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_ADMIN\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "resident", roles = { "RESIDENT" })
	void testCreateAdminByResidentForbidden() throws Exception {
		String requestBody = "{\n" +
				"  \"username\": \"newadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_ADMIN\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testCreateAdminWithMissingFields() throws Exception {
		User superAdminUser = new User();
		superAdminUser.setId(1L);
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);

		// Missing role field will cause bad request
		String requestBody = "{\n" +
				"  \"username\": \"newadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"phone\": \"13812345678\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testCreateAdminWithInvalidRole() throws Exception {
		User superAdminUser = new User();
		superAdminUser.setId(1L);
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);

		String requestBody = "{\n" +
				"  \"username\": \"newadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_INVALID\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("角色必须是管理员或超级管理员"));
	}

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testCreateAdminWithExistingUsername() throws Exception {
		User superAdminUser = new User();
		superAdminUser.setId(1L);
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		User existingUser = new User();
		existingUser.setUsername("existingadmin");
		existingUser.setRole(UserRole.ROLE_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);
		when(userMapper.findByUsername("existingadmin")).thenReturn(existingUser); // 用户名已存在

		String requestBody = "{\n" +
				"  \"username\": \"existingadmin\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"role\": \"ROLE_ADMIN\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		mockMvc.perform(post("/user/create-admin")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("用户名已存在"));
	}
}