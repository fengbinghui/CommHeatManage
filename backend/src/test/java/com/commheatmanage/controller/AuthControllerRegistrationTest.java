package com.commheatmanage.controller;

import com.commheatmanage.BaseTest;
import com.commheatmanage.entity.User;
import com.commheatmanage.mapper.UserMapper;
import com.commheatmanage.security.JwtUtil;
import com.commheatmanage.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerRegistrationTest extends BaseTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserMapper userMapper;

	@MockBean
	private JwtUtil jwtUtil;

	@MockBean
	private UserService userService;

	@Test
	void testRegisterUserSuccess() throws Exception {
		String requestBody = "{\n" +
				"  \"username\": \"testuser\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		when(userService.registerUser(any(User.class))).thenReturn(createDefaultUser());

		mockMvc.perform(post("/user/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(content().string("registered_pending"));
	}

	@Test
	void testRegisterUserWithInvalidIdCard() throws Exception {
		String requestBody = "{\n" +
				"  \"username\": \"testuser\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"invalid_id_card\"\n" +
				"}";

		when(userService.registerUser(any(User.class))).thenThrow(new IllegalArgumentException("身份证号格式不正确"));

		mockMvc.perform(post("/user/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("身份证号格式不正确"));
	}

	@Test
	void testRegisterUserWithExistingUsername() throws Exception {
		String requestBody = "{\n" +
				"  \"username\": \"existinguser\",\n" +
				"  \"password\": \"password123\",\n" +
				"  \"phone\": \"13812345678\",\n" +
				"  \"idCard\": \"110101199003077896\"\n" +
				"}";

		when(userService.registerUser(any(User.class))).thenThrow(new IllegalArgumentException("该用户名已存在"));

		mockMvc.perform(post("/user/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("该用户名已存在"));
	}

	@Test
	void testSendVerificationCodeSuccess() throws Exception {
		when(userService.sendVerificationCode(eq("13812345678"))).thenReturn(true);

		mockMvc.perform(post("/user/send-verification-code")
				.param("phone", "13812345678"))
				.andExpect(status().isOk())
				.andExpect(content().string("验证码已发送"));
	}

	@Test
	void testSendVerificationCodeWithInvalidPhone() throws Exception {
		when(userService.sendVerificationCode(eq("invalid_phone"))).thenReturn(false);

		mockMvc.perform(post("/user/send-verification-code")
				.param("phone", "invalid_phone"))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("手机号格式不正确"));
	}

	@Test
	void testVerifyCodeSuccess() throws Exception {
		when(userService.verifyCode(eq("13812345678"), eq("123456"))).thenReturn(true);

		mockMvc.perform(post("/user/verify-code")
				.param("phone", "13812345678")
				.param("code", "123456"))
				.andExpect(status().isOk())
				.andExpect(content().string("验证成功"));
	}

	@Test
	void testVerifyCodeWithInvalidCode() throws Exception {
		when(userService.verifyCode(eq("13812345678"), eq("wrong_code"))).thenReturn(false);

		mockMvc.perform(post("/user/verify-code")
				.param("phone", "13812345678")
				.param("code", "wrong_code"))
				.andExpect(status().isBadRequest())
				.andExpect(content().string("验证码错误或已过期"));
	}
}