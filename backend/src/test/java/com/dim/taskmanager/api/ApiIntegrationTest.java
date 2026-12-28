package com.dim.taskmanager.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;

/**
 * Base des tests qui traversent toute l'application : HTTP, sécurité, services et base H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
abstract class ApiIntegrationTest {

	protected static final String API = "/api/v1";
	protected static final String PASSWORD = "Motdepasse123!";

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected ObjectMapper objectMapper;

	@Autowired
	private EntityManager entityManager;

	/** Inscrit un utilisateur et retourne son ID. */
	protected long register(String userName) throws Exception {
		return postForJson(json(post(API + "/auth/register"), Map.of(
			"userName", userName,
			"name", "Nom",
			"firstName", "Prenom",
			"email", emailOf(userName),
			"password", PASSWORD
		))).at("/data/id").asLong();
	}

	/** Connecte un utilisateur et retourne son token JWT. */
	protected String login(String email, String password) throws Exception {
		String body = mockMvc.perform(json(post(API + "/auth/login"), Map.of("email", email, "password", password)))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		return objectMapper.readTree(body).get("token").asText();
	}

	/** Crée un projet et retourne son ID. */
	protected long createProject(String token, String name) throws Exception {
		return postForJson(json(authenticated(post(API + "/project"), token), Map.of("name", name)))
			.at("/data/id").asLong();
	}

	/** Relit une entité en base, sans passer par le cache de la transaction de test. */
	protected <T> T reload(Class<T> entityType, long id) {
		entityManager.flush();
		entityManager.clear();
		return entityManager.find(entityType, id);
	}

	protected static String emailOf(String userName) {
		return userName + "@example.com";
	}

	protected static MockHttpServletRequestBuilder authenticated(MockHttpServletRequestBuilder request, String token) {
		return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
	}

	protected MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, Object body) throws Exception {
		return request.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
	}

	protected JsonNode postForJson(MockHttpServletRequestBuilder request) throws Exception {
		String body = mockMvc.perform(request)
			.andExpect(status().isCreated())
			.andReturn().getResponse().getContentAsString();
		return objectMapper.readTree(body);
	}
}
