package com.dim.taskmanager.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.dim.taskmanager.task.entity.TaskEntity;
import com.dim.taskmanager.task.model.Priority;
import com.dim.taskmanager.task.model.Status;
import com.dim.taskmanager.task.repository.TaskRepository;

class TaskApiTest extends ApiIntegrationTest {

	@Autowired
	private TaskRepository taskRepository;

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
	void should_SaveTaskInProject_When_RequestIsValid() throws Exception {
		// Given
		long assigneeId = register("bob");

		// When
		postForJson(json(authenticated(post(API + "/task/{projectId}", projectId), token), Map.of(
			"title", "Maquette", "status", "TODO", "priority", "HIGH",
			"authorId", userId, "assignedTo", assigneeId)));

		// Then
		List<TaskEntity> tasks = taskRepository.findByProjectId(projectId);
		assertThat(tasks).hasSize(1);
		TaskEntity saved = reload(TaskEntity.class, tasks.getFirst().getId());
		assertThat(saved.getTitle()).isEqualTo("Maquette");
		assertThat(saved.getStatus()).isEqualTo(Status.TODO);
		assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
		assertThat(saved.getCompleted()).isFalse();
		assertThat(saved.getAuthor().getId()).isEqualTo(userId);
		assertThat(saved.getAssignedTo().getId()).isEqualTo(assigneeId);
	}

	@Test
	void should_Return400_When_TaskTitleIsMissing() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token),
				Map.of("authorId", userId)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.title").value("Le titre est obligatoire"));

		assertThat(taskRepository.findByProjectId(projectId)).isEmpty();
	}

	@Test
	void should_Return400WithAcceptedValues_When_StatusIsUnknown() throws Exception {
		mockMvc.perform(json(authenticated(post(API + "/task/{projectId}", projectId), token),
				Map.of("title", "Maquette", "authorId", userId, "status", "FINI")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value(
				"Valeur 'FINI' invalide pour le champ 'status'. Valeurs acceptées : [TODO, IN_PROGRESS, DONE]"));
	}

	@Test
	void should_Return401_When_CreatingTaskWithoutToken() throws Exception {
		mockMvc.perform(json(post(API + "/task/{projectId}", projectId),
				Map.of("title", "Maquette", "authorId", userId)))
			.andExpect(status().isUnauthorized());

		assertThat(taskRepository.findByProjectId(projectId)).isEmpty();
	}

	@Test
	void should_ReturnRequestedPage_When_ListingTasks() throws Exception {
		// Given
		createTask("Maquette");
		createTask("Integration");

		// When / Then
		mockMvc.perform(authenticated(get(API + "/task").param("size", "1"), token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content.length()").value(1))
			.andExpect(jsonPath("$.pageSize").value(1))
			.andExpect(jsonPath("$.totalElements").value(2))
			.andExpect(jsonPath("$.totalPages").value(2));
	}

	private void createTask(String title) throws Exception {
		postForJson(json(authenticated(post(API + "/task/{projectId}", projectId), token),
			Map.of("title", title, "authorId", userId)));
	}
}
