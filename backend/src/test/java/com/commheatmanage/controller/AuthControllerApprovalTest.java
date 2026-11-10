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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerApprovalTest extends BaseTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserMapper userMapper;

	@MockBean
	private JwtUtil jwtUtil;

	@MockBean
	private UserService userService;

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testApproveUserSuccess() throws Exception {
		User adminUser = createDefaultUser();
		adminUser.setRole(UserRole.ROLE_ADMIN.name());

		User targetUser = createDefaultUser();
		targetUser.setId(2L);
		targetUser.setUsername("testuser");
		targetUser.setActive(false);

		when(userMapper.selectOne(any())).thenReturn(adminUser);
		when(userService.updateActiveStatus(2L, true)).thenReturn(targetUser);

		mockMvc.perform(post("/user/approve/2"))
				.andExpect(status().isOk())
				.andExpect(content().string("activated"));

		verify(userService, times(1)).updateActiveStatus(2L, true);
	}

	@Test
	@WithMockUser(username = "superadmin", roles = { "SUPER_ADMIN" })
	void testApproveUserBySuperAdminSuccess() throws Exception {
		User superAdminUser = createDefaultUser();
		superAdminUser.setUsername("superadmin");
		superAdminUser.setRole(UserRole.ROLE_SUPER_ADMIN.name());

		User targetUser = createDefaultUser();
		targetUser.setId(2L);
		targetUser.setUsername("testuser");
		targetUser.setActive(false);

		when(userMapper.selectOne(any())).thenReturn(superAdminUser);
		when(userService.updateActiveStatus(2L, true)).thenReturn(targetUser);

		mockMvc.perform(post("/user/approve/2"))
				.andExpect(status().isOk())
				.andExpect(content().string("activated"));

		verify(userService, times(1)).updateActiveStatus(2L, true);
	}

	@Test
	@WithMockUser(username = "resident", roles = { "RESIDENT" })
	void testApproveUserByNonAdminForbidden() throws Exception {
		mockMvc.perform(post("/user/approve/2"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testApproveUserNotFound() throws Exception {
		User adminUser = createDefaultUser();
		adminUser.setRole(UserRole.ROLE_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(adminUser);
		when(userService.updateActiveStatus(999L, true)).thenReturn(null);

		mockMvc.perform(post("/user/approve/999"))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testDeactivateUserSuccess() throws Exception {
		User adminUser = createDefaultUser();
		adminUser.setRole(UserRole.ROLE_ADMIN.name());

		User targetUser = createDefaultUser();
		targetUser.setId(2L);
		targetUser.setUsername("testuser");
		targetUser.setActive(true);

		when(userMapper.selectOne(any())).thenReturn(adminUser);
		when(userService.updateActiveStatus(2L, false)).thenReturn(targetUser);

		mockMvc.perform(post("/user/deactivate/2"))
				.andExpect(status().isOk())
				.andExpect(content().string("deactivated"));

		verify(userService, times(1)).updateActiveStatus(2L, false);
	}

	@Test
	@WithMockUser(username = "admin", roles = { "ADMIN" })
	void testGetAllUsersSuccess() throws Exception {
		User adminUser = createDefaultUser();
		adminUser.setRole(UserRole.ROLE_ADMIN.name());

		when(userMapper.selectOne(any())).thenReturn(adminUser);
		when(userService.getAllUsers()).thenReturn(java.util.Arrays.asList(
				createDefaultUser()));

		mockMvc.perform(get("/user/users"))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@WithMockUser(username = "resident", roles = { "RESIDENT" })
	void testGetAllUsersByNonAdminForbidden() throws Exception {
		mockMvc.perform(get("/user/users"))
				.andExpect(status().isForbidden());
	}
}