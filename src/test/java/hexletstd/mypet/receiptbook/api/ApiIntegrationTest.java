package hexletstd.mypet.receiptbook.api;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {
	private static final String PASSWORD = "password123";
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void registerLoginAndCreatePublicContent() throws Exception {
		String email = uniqueEmail();
		MvcResult registered = register(email);

		long userId = read(registered).get("id").asLong();
		String token = login(email);

		long tagId = createTag(token, "Вегетарианское");
		long ingredientId = createIngredient(token, "Соль");
		long categoryId = firstCategoryId();

		MvcResult book = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Публичная книга",
					"description": "Описание",
					"visibility": "PUBLIC",
					"tagIds": [%d]
					}
					"""
		  	.formatted(tagId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.visibility").value("PUBLIC"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.authorId").value(userId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.recipeCount").value(0))
		 .andReturn();
		long bookId = read(book).get("id").asLong();

		MvcResult recipe = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Суп",
					"description": "Вкусный суп",
					"categoryId": %d,
					"difficulty": "EASY",
					"cuisine": "RUSSIAN",
					"portions": 2,
					"calories": 150,
					"time": 30,
					"bookId": %d,
					"tagIds": [%d],
					"steps": [{"description": "Вскипятить воду"}],
					"ingredients": [{"ingredientId": %d, "amount": 5.0, "unit": "GRAM"}]
					}
					"""
		  	.formatted(categoryId, bookId, tagId, ingredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.bookId").value(bookId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.steps.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.steps[0].stepNumber").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients[0].unitLabel").value("г"))
		 .andReturn();
		long recipeId = read(recipe).get("id").asLong();

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.total").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].id").value(bookId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].recipeCount").value(1));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/recipes/{id}", recipeId))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(recipeId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients[0].ingredientName").value("Соль"));
	}

	@Test
	void privateBookIsHiddedAndForeignWriteIsForbidden() throws Exception {
		String ownerEmail = uniqueEmail();
		register(ownerEmail);
		String ownerToken = login(ownerEmail);
		long tagId = createTag(ownerToken, "Приватное");

		long privateBookId = createBook(ownerToken, "Приватная книга", "PRIVATE", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.total").value(0));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books/{id}", privateBookId))
		 .andExpect(MockMvcResultMatchers.status().isNotFound());

		String otherEmail = uniqueEmail();
		register(otherEmail);
		String otherToken = login(otherEmail);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", privateBookId)
		  .header("Authorization", "Bearer " + otherToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Взлом\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());

		long publicBookId = createBook(ownerToken, "Публичная книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", publicBookId)
		  .header("Authorization", "Bearer " + otherToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Взлом\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/tags")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Без токена\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());
	}

	private MvcResult register(String email) throws Exception {
		return mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/users")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"fullName": "Test User",
					"email": "%s",
					"password": "%s"
					}
					"""
		  	.formatted(email, PASSWORD)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.email").value(email))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("USER"))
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
		 .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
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

	private long firstCategoryId() throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders.get("/api/categories"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").isNumber())
		 .andReturn();
		return read(result).get(0).get("id").asLong();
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

	private String uniqueEmail() {
		return "user-" + UUID.randomUUID() + "@example.com";
	}

	private JsonNode read(MvcResult result) throws Exception {
		return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
	}
}
