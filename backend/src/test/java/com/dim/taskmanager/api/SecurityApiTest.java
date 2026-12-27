package com.dim.taskmanager.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;

class SecurityApiTest extends ApiIntegrationTest {

	@Test
	void should_Return401_When_TokenIsMissing() throws Exception {
		mockMvc.perform(get(API + "/task"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error").value("Utilisateur non identifié"))
			.andExpect(jsonPath("$.message").value("Token absent, invalide ou expiré"));
	}

	@Test
	void should_Return401_When_TokenIsInvalid() throws Exception {
		mockMvc.perform(authenticated(get(API + "/task"), "pas-un-token"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void should_Return403_When_UserCallsAdminRoute() throws Exception {
		register("alice");
		String token = login(emailOf("alice"), PASSWORD);

		mockMvc.perform(authenticated(get(API + "/admin/users"), token))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.error").value("Accès refusé"));
	}

	@Test
	void should_ListUsersWithoutAdmins_When_AdminCallsAdminRoute() throws Exception {
		register("alice");
		String token = login("admin@example.com", "admin-password");

		mockMvc.perform(authenticated(get(API + "/admin/users"), token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[?(@.userName == 'alice')]").exists())
			.andExpect(jsonPath("$.content[?(@.userName == 'admin')]").doesNotExist());
	}

	@Test
	void should_Return409_When_EmailIsAlreadyUsed() throws Exception {
		register("alice");

		mockMvc.perform(json(post(API + "/auth/register"), Map.of(
				"userName", "alice2", "email", emailOf("alice"), "password", PASSWORD)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.error").value("Email déjà utilisé"));
	}
}
