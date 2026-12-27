package com.dim.taskmanager.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskApiTest extends ApiIntegrationTest {

	private String token;
	private long userId;
	private long projectId;

	@BeforeEach
	void setUp() throws Exception {
		userId = register("alice");
		token = login(emailOf("alice"), PASSWORD);
		projectId = createProject(token, "Refonte");
	}

	@Test
	void should_CreateTaskInProject() throws Exception {
		long assigneeId = register("bob");

		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token), Map.of(
				"title", "Maquette", "status", "TODO", "priority", "HIGH",
				"authorId", userId, "assignedTo", assigneeId)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.data.title").value("Maquette"))
			.andExpect(jsonPath("$.data.status").value("TODO"))
			.andExpect(jsonPath("$.data.priority").value("HIGH"))
			.andExpect(jsonPath("$.data.completed").value(false))
			.andExpect(jsonPath("$.data.project.id").value(projectId))
			.andExpect(jsonPath("$.data.authorId").value(userId))
			.andExpect(jsonPath("$.data.assignedToId").value(assigneeId));
	}

	@Test
	void should_ListTasksWithPagination() throws Exception {
		createTask("Maquette");
		createTask("Integration");

		mockMvc.perform(authenticated(get(API + "/task").param("size", "1"), token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content.length()").value(1))
			.andExpect(jsonPath("$.pageSize").value(1))
			.andExpect(jsonPath("$.totalElements").value(2))
			.andExpect(jsonPath("$.totalPages").value(2));
	}

	@Test
	void should_Return400_When_TaskTitleIsMissing() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token),
				Map.of("authorId", userId)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.title").value("Le titre est obligatoire"));
	}

	@Test
	void should_Return400WithAcceptedValues_When_StatusIsUnknown() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token),
				Map.of("title", "Maquette", "authorId", userId, "status", "FINI")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value(
				"Valeur 'FINI' invalide pour le champ 'status'. Valeurs acceptées : [TODO, IN_PROGRESS, DONE]"));
	}

	private void createTask(String title) throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token),
				Map.of("title", title, "authorId", userId)))
			.andExpect(status().isCreated());
	}
}
