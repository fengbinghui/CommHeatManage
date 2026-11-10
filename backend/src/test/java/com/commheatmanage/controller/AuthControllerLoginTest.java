package com.commheatmanage.controller;

import com.commheatmanage.BaseTest;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerLoginTest extends BaseTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserMapper userMapper;

	@MockBean
	private JwtUtil jwtUtil;

	@MockBean
	private UserService userService;

	@Test
	void testLoginSuccessWithUsername() throws Exception {
		User mockUser = createDefaultUser();

		when(userMapper.selectOne(any())).thenReturn(mockUser);
		when(jwtUtil.generateToken(eq("testuser"), eq(UserRole.ROLE_RESIDENT.name()))).thenReturn("test-jwt-token");

		String requestBody = "{\n" +
				"  \"username\": \"testuser\",\n" +
				"  \"password\": \"password123\"\n" +
				"}";

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("test-jwt-token"))
				.andExpect(jsonPath("$.role").value(UserRole.ROLE_RESIDENT.name()));
	}

	@Test
	void testLoginSuccessWithPhone() throws Exception {
		User mockUser = createDefaultUserWithPhone();

		when(userMapper.selectOne(any())).thenReturn(mockUser);
		when(jwtUtil.generateToken(eq("testuser"), eq(UserRole.ROLE_RESIDENT.name()))).thenReturn("test-jwt-token");

		String requestBody = "{\n" +
				"  \"username\": \"13812345678\",\n" +
				"  \"password\": \"password123\"\n" +
				"}";

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").value("test-jwt-token"))
				.andExpect(jsonPath("$.role").value(UserRole.ROLE_RESIDENT.name()));
	}

	@Test
	void testLoginWithInvalidCredentials() throws Exception {
		when(userMapper.selectOne(any())).thenReturn(null);

		String requestBody = "{\n" +
				"  \"username\": \"testuser\",\n" +
				"  \"password\": \"wrongpassword\"\n" +
				"}";

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().is(401))
				.andExpect(content().string("invalid credentials"));
	}

	@Test
	void testLoginWithInactiveAccount() throws Exception {
		User mockUser = createInactiveUser();

		when(userMapper.selectOne(any())).thenReturn(mockUser);

		String requestBody = "{\n" +
				"  \"username\": \"testuser\",\n" +
				"  \"password\": \"password123\"\n" +
				"}";

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().is(403))
				.andExpect(content().string("account_not_active"));
	}

	@Test
	void testLoginUserNotFound() throws Exception {
		when(userMapper.selectOne(any())).thenReturn(null);

		String requestBody = "{\n" +
				"  \"username\": \"nonexistentuser\",\n" +
				"  \"password\": \"password123\"\n" +
				"}";

		mockMvc.perform(post("/user/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().is(401))
				.andExpect(content().string("invalid credentials"));
	}
}