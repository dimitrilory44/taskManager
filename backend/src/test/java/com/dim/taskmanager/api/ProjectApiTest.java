package com.dim.taskmanager.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProjectApiTest extends ApiIntegrationTest {

	private String token;

	@BeforeEach
	void setUp() throws Exception {
		register("alice");
		token = login(emailOf("alice"), PASSWORD);
	}

	@Test
	void should_CreateProject() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/project"), token),
				Map.of("name", "Refonte", "description", "Nouveau site")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.data.id").isNumber())
			.andExpect(jsonPath("$.data.name").value("Refonte"))
			.andExpect(jsonPath("$.data.description").value("Nouveau site"));
	}

	@Test
	void should_Return400_When_ProjectNameIsBlank() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/project"), token), Map.of("name", " ")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.name").exists());
	}

	@Test
	void should_UpdateProjectNameAndDescription() throws Exception {
		long projectId = createProject(token, "Refonte");

		mockMvc.perform(json(authenticated(put(API + "/project/{id}", projectId), token),
				Map.of("name", "Refonte v2", "description", "Lot 2")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.id").value(projectId))
			.andExpect(jsonPath("$.data.name").value("Refonte v2"))
			.andExpect(jsonPath("$.data.description").value("Lot 2"));
	}
}
