package hexletstd.mypet.receiptbook.api;

import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Интеграционные тесты Stage 3: со-авторы, предложения и форки.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Stage3IntegrationTest {
	private static final String PASSWORD = "password123";
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private EntityManager entityManager;

	/**
	 * Проверяет добавление, права, обновление и удаление со-автора.
	 */
	@Test
	void collaboratorsHaveReadWriteAndDeletePermissions() throws Exception {
		String ownerEmail = uniqueEmail();
		String collaboratorEmail = uniqueEmail();
		register(ownerEmail);
		register(collaboratorEmail);
		String ownerToken = login(ownerEmail);
		String collaboratorToken = login(collaboratorEmail);
		long tagId = createTag(ownerToken, "Со-авторы");
		long bookId = createBook(ownerToken, "Приватная книга", "PRIVATE", tagId);

		MvcResult created = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books/{id}/collaborators", bookId)
		  .header("Authorization", "Bearer " + ownerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"email": "%s",
					"permissions": ["WRITE", "DELETE"]
					}
					"""
		  	.formatted(collaboratorEmail)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.permissions.length()").value(3))
		 .andReturn();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books/{id}/collaborators", bookId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books")
		  .header("Authorization", "Bearer " + collaboratorToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].canEdit").value(true))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].canDelete").value(true));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Изменено со-автором\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Изменено со-автором"));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books/{id}/collaborators", bookId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());

		long collaboratorId = read(created).get("id").asLong();
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.delete("/api/books/{id}/collaborators/{collaboratorId}", bookId, collaboratorId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isNoContent());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	/**
	 * Проверяет, что READ-со-автор видит книгу и рецепт, но не может их менять.
	 */
	@Test
	void readOnlyCollaboratorCannotEdit() throws Exception {
		String ownerEmail = uniqueEmail();
		String collaboratorEmail = uniqueEmail();
		register(ownerEmail);
		register(collaboratorEmail);
		String ownerToken = login(ownerEmail);
		String collaboratorToken = login(collaboratorEmail);
		long tagId = createTag(ownerToken, "Только чтение");
		long bookId = createBook(ownerToken, "Закрытая книга", "PRIVATE", tagId);
		long recipeId = createRecipe(ownerToken, bookId, "Закрытый рецепт");

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books/{id}/collaborators", bookId)
		  .header("Authorization", "Bearer " + ownerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"email": "%s",
					"permissions": ["READ"]
					}
					"""
		  	.formatted(collaboratorEmail)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.canEdit").value(false))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.canDelete").value(false));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Нельзя\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.canEdit").value(false))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.canDelete").value(false));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + collaboratorToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Нельзя\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());
	}

	/**
	 * Проверяет создание, принятие и применение предложения.
	 */
	@Test
	void proposalCanBeAccepted() throws Exception {
		String ownerEmail = uniqueEmail();
		String proposerEmail = uniqueEmail();
		register(ownerEmail);
		register(proposerEmail);
		String ownerToken = login(ownerEmail);
		String proposerToken = login(proposerEmail);
		long tagId = createTag(ownerToken, "Предложения");
		long bookId = createBook(ownerToken, "Публичная книга", "PUBLIC", tagId);
		long recipeId = createRecipe(ownerToken, bookId, "Старое название");

		MvcResult created = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes/{id}/proposals", recipeId)
		  .header("Authorization", "Bearer " + proposerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(
				  """
					{
					"comment": "Новое название",
					"payload": {"title": "Новое название"}
					}
					"""
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("PENDING"))
		 .andReturn();

		long proposalId = read(created).get("id").asLong();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes/{id}/proposals", recipeId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.total").value(1));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/proposals/{id}/accept", proposalId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("ACCEPTED"));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Новое название"));
	}

	/**
	 * Проверяет конфликт версий, дубликат pending и отзыв предложения.
	 */
	@Test
	void proposalConflictDuplicateAndWithdraw() throws Exception {
		String ownerEmail = uniqueEmail();
		String proposerEmail = uniqueEmail();
		register(ownerEmail);
		register(proposerEmail);
		String ownerToken = login(ownerEmail);
		String proposerToken = login(proposerEmail);
		long tagId = createTag(ownerToken, "Конфликты");
		long bookId = createBook(ownerToken, "Публичная книга", "PUBLIC", tagId);
		long recipeId = createRecipe(ownerToken, bookId, "Рецепт");

		long firstProposalId = createProposal(proposerToken, recipeId, "Первое изменение");
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes/{id}/proposals", recipeId)
		  .header("Authorization", "Bearer " + proposerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"payload\":{\"title\":\"Дубликат\"}}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + ownerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Версия владельца\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk());

		entityManager.flush();
		entityManager.clear();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/proposals/{id}/accept", firstProposalId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isConflict());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/proposals/{id}", firstProposalId)
		  .header("Authorization", "Bearer " + ownerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("CONFLICTED"));

		long secondProposalId = createProposal(proposerToken, recipeId, "Второе изменение");
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/proposals/{id}/withdraw", secondProposalId)
		  .header("Authorization", "Bearer " + proposerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("WITHDRAWN"));
	}

	/**
	 * Проверяет, что предложения принимаются только для публичных книг.
	 */
	@Test
	void proposalsRejectPrivateBooks() throws Exception {
		String ownerEmail = uniqueEmail();
		String proposerEmail = uniqueEmail();
		register(ownerEmail);
		register(proposerEmail);
		String ownerToken = login(ownerEmail);
		String proposerToken = login(proposerEmail);
		long tagId = createTag(ownerToken, "Приватные предложения");
		long bookId = createBook(ownerToken, "Приватная", "PRIVATE", tagId);
		long recipeId = createRecipe(ownerToken, bookId, "Приватный рецепт");

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes/{id}/proposals", recipeId)
		  .header("Authorization", "Bearer " + proposerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"payload\":{\"title\":\"Нельзя\"}}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	/**
	 * Проверяет форк публичной книги: приватность, копирование и атрибуция.
	 */
	@Test
	void publicBookCanBeForked() throws Exception {
		String ownerEmail = uniqueEmail();
		String forkerEmail = uniqueEmail();
		register(ownerEmail);
		register(forkerEmail);
		String ownerToken = login(ownerEmail);
		String forkerToken = login(forkerEmail);
		long tagId = createTag(ownerToken, "Форки");
		long ingredientId = createIngredient(ownerToken, "Мука");
		long bookId = createBook(ownerToken, "Исходная книга", "PUBLIC", tagId);
		createFullRecipe(ownerToken, bookId, tagId, ingredientId, "Исходный рецепт");

		entityManager.flush();
		entityManager.clear();

		MvcResult forked = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books/{id}/fork", bookId)
		  .header("Authorization", "Bearer " + forkerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.visibility").value("PRIVATE"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.forkedFromId").value(bookId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.forkedFromTitle").value("Исходная книга"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.canEdit").value(true))
		 .andReturn();

		long forkId = read(forked).get("id").asLong();
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes")
		  .param("bookId", String.valueOf(forkId))
		  .header("Authorization", "Bearer " + forkerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].title").value("Исходный рецепт"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].steps.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].ingredients.length()").value(1));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", forkId)
		  .header("Authorization", "Bearer " + forkerToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Мой форк\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk());
	}

	/**
	 * Проверяет, что приватную книгу нельзя форкнуть.
	 */
	@Test
	void privateBookCannotBeForked() throws Exception {
		String ownerEmail = uniqueEmail();
		String forkerEmail = uniqueEmail();
		register(ownerEmail);
		register(forkerEmail);
		String ownerToken = login(ownerEmail);
		String forkerToken = login(forkerEmail);
		long tagId = createTag(ownerToken, "Закрытые форки");
		long bookId = createBook(ownerToken, "Приватная", "PRIVATE", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books/{id}/fork", bookId)
		  .header("Authorization", "Bearer " + forkerToken)
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	private long createProposal(String token, long recipeId, String title) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes/{id}/proposals", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"payload\":{\"title\":\"" + title + "\"}}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private MvcResult register(String email) throws Exception {
		return mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/users")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"fullName": "Пользователь",
					"email": "%s",
					"password": "%s"
					}
					"""
		  	.formatted(email, PASSWORD)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
	}

	private String login(String email) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/login")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"email": "%s",
					"password": "%s"
					}
					"""
		  	.formatted(email, PASSWORD)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andReturn();
		return read(result).get("token").asText();
	}

	private long createTag(String token, String title) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/tags")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"" + title + "\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private long createIngredient(String token, String name) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/ingredients")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"name\":\"" + name + "\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private long createBook(String token, String title, String visibility, long tagId) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "%s",
					"visibility": "%s",
					"tagIds": [%d]
					}
					"""
		  	.formatted(title, visibility, tagId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private long createRecipe(String token, long bookId, String title) throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "%s",
					"time": 30,
					"bookId": %d
					}
					"""
		  	.formatted(title, bookId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private long createFullRecipe(String token, long bookId, long tagId, long ingredientId, String title)
			throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "%s",
					"time": 30,
					"bookId": %d,
					"tagIds": [%d],
					"steps": [{"description": "Шаг"}],
					"ingredients": [{"ingredientId": %d, "amount": 1.0, "unit": "GRAM"}]
					}
					"""
		  	.formatted(title, bookId, tagId, ingredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andReturn();
		return read(result).get("id").asLong();
	}

	private String uniqueEmail() {
		return "stage3-" + UUID.randomUUID() + "@example.com";
	}

	private JsonNode read(MvcResult result) throws Exception {
		return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
	}
}
