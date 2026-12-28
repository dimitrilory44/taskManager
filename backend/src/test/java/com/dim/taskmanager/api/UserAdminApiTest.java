package com.dim.taskmanager.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dim.taskmanager.user.entity.UserEntity;

class UserAdminApiTest extends ApiIntegrationTest {

	private static final String USERS = API + "/admin/users";
	private static final long UNKNOWN_ID = 999_999;

	private String adminToken;
	private long userId;

	@BeforeEach
	void setUp() throws Exception {
		adminToken = login("admin@example.com", "admin-password");
		userId = register("alice");
	}

	@Test
	void should_ListUsersWithoutAdmins_When_CallerIsAdmin() throws Exception {
		mockMvc.perform(authenticated(get(USERS), adminToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[?(@.userName == 'alice')]").exists())
			.andExpect(jsonPath("$.content[?(@.userName == 'admin')]").doesNotExist());
	}

	@Test
	void should_Return403_When_CallerIsNotAdmin() throws Exception {
		// Given
		String userToken = login(emailOf("alice"), PASSWORD);

		// When / Then
		mockMvc.perform(authenticated(get(USERS), userToken))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.error").value("Accès refusé"));
	}

	@Test
	void should_DeleteUser_When_CallerIsAdmin() throws Exception {
		mockMvc.perform(authenticated(delete(USERS + "/{id}", userId), adminToken))
			.andExpect(status().isOk());

		assertThat(reload(UserEntity.class, userId)).isNull();
	}

	@Test
	void should_KeepUser_When_CallerIsNotAdmin() throws Exception {
		// Given
		String userToken = login(emailOf("alice"), PASSWORD);

		// When
		mockMvc.perform(authenticated(delete(USERS + "/{id}", userId), userToken))
			.andExpect(status().isForbidden());

		// Then
		assertThat(reload(UserEntity.class, userId)).isNotNull();
	}

	@Test
	void should_Return404_When_DeletedUserDoesNotExist() throws Exception {
		mockMvc.perform(authenticated(delete(USERS + "/{id}", UNKNOWN_ID), adminToken))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.error").value("Utilisateur non trouvé"));
	}
}
