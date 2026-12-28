package com.dim.taskmanager.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dim.taskmanager.project.entity.ProjectEntity;
import com.fasterxml.jackson.databind.JsonNode;

class ProjectApiTest extends ApiIntegrationTest {

	private String token;
	private long userId;

	@BeforeEach
	void setUp() throws Exception {
		userId = register("alice");
		token = login(emailOf("alice"), PASSWORD);
	}

	@Test
	void should_CreateProjectOwnedByCurrentUser_When_RequestIsValid() throws Exception {
		// Given
		Map<String, String> request = Map.of("name", "Refonte", "description", "Nouveau site");

		// When
		JsonNode response = postForJson(json(authenticated(post(API + "/project"), token), request));

		// Then
		ProjectEntity saved = reload(ProjectEntity.class, response.at("/data/id").asLong());
		assertThat(saved.getName()).isEqualTo("Refonte");
		assertThat(saved.getDescription()).isEqualTo("Nouveau site");
		assertThat(saved.getUser().getId()).isEqualTo(userId);
	}

	@Test
	void should_Return400_When_CreatedProjectNameIsBlank() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/project"), token), Map.of("name", " ")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.name").exists());
	}

	@Test
	void should_Return401_When_CreatingProjectWithoutToken() throws Exception {
		mockMvc.perform(json(post(API + "/project"), Map.of("name", "Refonte")))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void should_SaveNameAndDescription_When_ProjectIsUpdated() throws Exception {
		// Given
		long projectId = createProject(token, "Refonte");

		// When
		mockMvc.perform(json(authenticated(put(API + "/project/{id}", projectId), token),
				Map.of("name", "Refonte v2", "description", "Lot 2")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.id").value(projectId));

		// Then
		ProjectEntity saved = reload(ProjectEntity.class, projectId);
		assertThat(saved.getName()).isEqualTo("Refonte v2");
		assertThat(saved.getDescription()).isEqualTo("Lot 2");
	}

	@Test
	void should_KeepProjectUnchanged_When_UpdatedNameIsBlank() throws Exception {
		// Given
		long projectId = createProject(token, "Refonte");

		// When
		mockMvc.perform(json(authenticated(put(API + "/project/{id}", projectId), token), Map.of("name", " ")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.name").exists());

		// Then
		assertThat(reload(ProjectEntity.class, projectId).getName()).isEqualTo("Refonte");
	}

	@Test
	void should_KeepProjectUnchanged_When_UpdatingWithoutToken() throws Exception {
		// Given
		long projectId = createProject(token, "Refonte");

		// When
		mockMvc.perform(json(put(API + "/project/{id}", projectId), Map.of("name", "Pirate")))
			.andExpect(status().isUnauthorized());

		// Then
		assertThat(reload(ProjectEntity.class, projectId).getName()).isEqualTo("Refonte");
	}
}
