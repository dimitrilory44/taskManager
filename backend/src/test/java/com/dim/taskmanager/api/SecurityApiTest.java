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
	void should_Return401_When_PasswordIsWrong() throws Exception {
		// Given
		register("alice");

		// When / Then
		mockMvc.perform(json(post(API + "/auth/login"), Map.of(
				"email", emailOf("alice"), "password", "mauvais-mot-de-passe")))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error").value("Identifiants invalides"));
	}

	@Test
	void should_Return400_When_RegisteredEmailIsInvalid() throws Exception {
		mockMvc.perform(json(post(API + "/auth/register"), Map.of(
				"userName", "alice", "email", "pas-un-email", "password", PASSWORD)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.email").value("L'email doit être valide"));
	}

	@Test
	void should_Return409_When_EmailIsAlreadyUsed() throws Exception {
		// Given
		register("alice");

		// When / Then
		mockMvc.perform(json(post(API + "/auth/register"), Map.of(
				"userName", "alice2", "email", emailOf("alice"), "password", PASSWORD)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.error").value("Email déjà utilisé"));
	}
}
