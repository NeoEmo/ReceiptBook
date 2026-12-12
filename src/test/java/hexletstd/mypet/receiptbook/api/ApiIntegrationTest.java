package hexletstd.mypet.receiptbook.api;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Интеграционные тесты HTTP API ReceiptBook.
 * <p>
 * Проверяют регистрацию и логин, JWT-аутентификацию, CRUD книг и рецептов,
 * видимость, права доступа и контракт обязательных/необязательных полей.
 * Тесты выполняются на H2 в профиле {@code test} и откатываются после каждого метода.
 */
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

	/**
	 * Проверяет полный happy-path: регистрация, логин, создание книги и рецепта,
	 * вложенные шаги/ингредиенты и чтение публичного контента.
	 */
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

	/**
	 * Проверяет, что приватная книга скрыта от посторонних,
	 * а запись в чужую публичную книгу запрещена.
	 */
	@Test
	void privateBookIsHiddenAndForeignWriteIsForbidden() throws Exception {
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

	/**
	 * Проверяет, что книга с одним обязательным полем получает дефолтные значения:
	 * видимость {@code PRIVATE}, пустые теги, нулевой счётчик рецептов.
	 */
	@Test
	void bookWithOnlyRequiredFieldsUsesDefaults() throws Exception {
		String email = uniqueEmail();
		long userId = read(register(email)).get("id").asLong();
		String token = login(email);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Минимальная книга\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.visibility").value("PRIVATE"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.authorId").value(userId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.recipeCount").value(0))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.description").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags").isEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt").isNotEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.updatedAt").isNotEmpty());
	}

	/**
	 * Проверяет, что рецепт с обязательными полями получает {@code UNKNOWN}
	 * для сложности/кухни, пустые коллекции и не содержит необязательных полей.
	 */
	@Test
	void recipeWithOnlyRequiredFieldsUsesDefaults() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Минимальный рецепт");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Минимальный суп",
					"time": 30,
					"bookId": %d
					}
					"""
		  	.formatted(bookId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isCreated())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.difficulty").value("UNKNOWN"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.cuisine").value("UNKNOWN"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.category").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.description").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.portions").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.calories").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags").isEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.steps").isEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients").isEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt").isNotEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.updatedAt").isNotEmpty());
	}

	/**
	 * Проверяет семантику PATCH: отсутствующие поля не меняются,
	 * а переданные {@code null}/пустые коллекции очищают значения.
	 */
	@Test
	void patchKeepsAbsentFieldsAndClearsOptional() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Патч");
		long ingredientId = createIngredient(token, "Сахар");
		long categoryId = firstCategoryId();
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		long recipeId =
				read(createFullRecipe(token, bookId, categoryId, tagId, ingredientId)).get("id").asLong();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Новый суп\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Новый суп"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.portions").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.calories").value(150))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.category.id").value(categoryId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags[0].id").value(tagId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.steps.length()").value(1));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content(
				  """
					{
					"portions": null,
					"calories": null,
					"categoryId": null,
					"steps": [],
					"ingredients": []
					}
					"""
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.portions").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.calories").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.category").doesNotExist())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.steps").isEmpty())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients").isEmpty());
	}

	/**
	 * Проверяет, что некорректный рецепт отклоняется с кодом 400.
	 */
	@Test
	void invalidRecipePayloadsReturn400() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Валидация");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"\",\"time\":30,\"bookId\":" + bookId + "}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Суп\",\"bookId\":" + bookId + "}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Суп\",\"time\":30}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Суп\",\"time\":30,\"bookId\":" + bookId + ",\"portions\":-1}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());
	}

	/**
	 * Проверяет, что {@code visibility: null} в PATCH отклоняется,
	 * а отсутствие поля не меняет текущую видимость.
	 */
	@Test
	void bookVisibilityCannotBeNullOnPatch() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Видимость");
		long bookId = createBook(token, "Книга", "PRIVATE", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"visibility\":null}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/books/{id}", bookId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"description\":\"Новое описание\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.description").value("Новое описание"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.tags[0].id").value(tagId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.visibility").value("PRIVATE"));
	}

	/**
	 * Проверяет ротацию refresh-токена, атрибуты cookie и обнаружение повторного использования.
	 */
	@Test
	void refreshTokensRotateAndDetectReuse() throws Exception {
		String email = uniqueEmail();
		register(email);

		MvcResult login = mockMvc
			.perform(loginRequest(email))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.expiresIn").value(900))
		 .andReturn();

		Cookie firstRefresh = login.getResponse().getCookie("refresh_token");
		Assertions.assertNotNull(firstRefresh);
		String setCookie = login.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		Assertions.assertNotNull(setCookie);
		Assertions.assertTrue(setCookie.contains("HttpOnly"));
		Assertions.assertTrue(setCookie.contains("SameSite=Strict"));
		Assertions.assertTrue(setCookie.contains("Path=/api/auth"));

		MvcResult refreshed = mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/refresh").cookie(firstRefresh))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
		 .andReturn();

		Cookie secondRefresh = refreshed.getResponse().getCookie("refresh_token");
		Assertions.assertNotNull(secondRefresh);
		Assertions.assertNotEquals(firstRefresh.getValue(), secondRefresh.getValue());

		mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/refresh").cookie(firstRefresh))
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());

		mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/refresh").cookie(secondRefresh))
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());
	}

	/**
	 * Проверяет, что logout отзывает refresh-токен и очищает cookie.
	 */
	@Test
	void logoutRevokesRefreshToken() throws Exception {
		String email = uniqueEmail();
		register(email);
		AuthSession session = loginWithRefresh(email);

		MvcResult logout = mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/logout").cookie(session.refreshCookie()))
		 .andExpect(MockMvcResultMatchers.status().isNoContent())
		 .andReturn();
		String setCookie = logout.getResponse().getHeader(HttpHeaders.SET_COOKIE);
		Assertions.assertNotNull(setCookie);
		Assertions.assertTrue(setCookie.contains("Max-Age=0"));

		mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/refresh").cookie(session.refreshCookie()))
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());
	}

	/**
	 * Проверяет, что смена пароля отзывает все refresh-токены пользователя.
	 */
	@Test
	void passwordChangeRevokesRefreshTokens() throws Exception {
		String email = uniqueEmail();
		register(email);
		AuthSession session = loginWithRefresh(email);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/users/me")
		  .header("Authorization", "Bearer " + session.token())
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"password": "newpassword123",
					"currentPassword": "%s"
					}
					"""
		  	.formatted(PASSWORD)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk());

		mockMvc
			.perform(MockMvcRequestBuilders.post("/api/auth/refresh").cookie(session.refreshCookie()))
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());
	}

	/**
	 * Проверяет, что поиск экранирует служебные символы LIKE.
	 */
	@Test
	void searchEscapesLikeWildcards() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		createTag(token, "Скидка 100%");
		createTag(token, "Обычный");

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/tags").param("q", "100%"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value("Скидка 100%"));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/tags").param("q", "%"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value("Скидка 100%"));
	}

	/**
	 * Проверяет, что ошибки валидации рецепта приходят с привязкой к полям.
	 */
	@Test
	void recipeValidationReturnsFieldErrors() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Ошибки полей");
		long ingredientId = createIngredient(token, "Мука");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "",
					"time": 0,
					"bookId": %d,
					"portions": 0,
					"steps": [{"description": ""}],
					"ingredients": [{"ingredientId": %d, "amount": 0, "unit": "GRAM"}]
					}
					"""
		  	.formatted(bookId, ingredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors.title").exists())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors.time").exists())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors.portions").exists())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors['steps[0].description']").exists())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors['ingredients[0].amount']").exists());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Тип поля",
					"time": 30,
					"bookId": %d,
					"portions": "Много"
					}
					"""
		  	.formatted(bookId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors.portions").exists());
	}

	/**
	 * Проверяет, что повторяющийся ингредиент в рецепте отклоняется с кодом 400.
	 */
	@Test
	void duplicateRecipeIngredientReturns400() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Дубликат");
		long ingredientId = createIngredient(token, "Мука");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Дублированный рецепт",
					"time": 30,
					"bookId": %d,
					"ingredients": [
						{"ingredientId": %d, "amount": 1.0, "unit": "GRAM"},
						{"ingredientId": %d, "amount": 2.0, "unit": "GRAM"}
					]
					}
					"""
		  	.formatted(bookId, ingredientId, ingredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.fieldErrors['ingredients[1].ingredientId']").exists());
	}

	/**
	 * Проверяет, что ингредиенты рецепта обновляются на месте без конфликта уникальности.
	 */
	@Test
	void patchRecipeIngredientsInPlace() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Ингредиенты");
		long categoryId = firstCategoryId();
		long firstIngredientId = createIngredient(token, "Сахар");
		long secondIngredientId = createIngredient(token, "Соль");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);
		long recipeId =
				read(createFullRecipe(token, bookId, categoryId, tagId, firstIngredientId)).get("id").asLong();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"ingredients": [
						{"ingredientId": %d, "amount": 0.5, "unit": "PIECE"}
					]
					}
					"""
		  	.formatted(firstIngredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients[0].ingredientId").value(firstIngredientId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients[0].amount").value(0.5));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"ingredients": [
						{"ingredientId": %d, "amount": 1.0, "unit": "GRAM"},
						{"ingredientId": %d, "amount": 2.0, "unit": "GRAM"}
					]
					}
					"""
		  	.formatted(firstIngredientId, secondIngredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients.length()").value(2));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"ingredients": [
						{"ingredientId": %d, "amount": 3.0, "unit": "GRAM"}
					]
					}
					"""
		  	.formatted(secondIngredientId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients[0].ingredientId").value(secondIngredientId));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/recipes/{id}", recipeId)
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"ingredients\": []}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.ingredients").isEmpty());
	}

	/**
	 * Проверяет, что HEAD доступен там же, где публичный GET.
	 */
	@Test
	void headRequestsArePublic() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.head("/api/books"))
		 .andExpect(MockMvcResultMatchers.status().isOk());
		mockMvc
			.perform(MockMvcRequestBuilders.head("/api/tags"))
		 .andExpect(MockMvcResultMatchers.status().isOk());
		mockMvc
			.perform(MockMvcRequestBuilders.head("/api/categories"))
		 .andExpect(MockMvcResultMatchers.status().isOk());
	}

	/**
	 * Проверяет, что регистрация отклоняет слишком короткий и слишком длинный пароль.
	 */
	@Test
	void registrationRejectsWeakPasswords() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/users")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"fullName": "Слабый пароль",
					"email": "%s",
					"password": "short"
					}
					"""
		  	.formatted(uniqueEmail())
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/users")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"fullName": "Длинный пароль",
					"email": "%s",
					"password": "%s"
					}
					"""
		  	.formatted(uniqueEmail(), "a".repeat(73))
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());
	}

	/**
	 * Проверяет пагинацию и сортировку книг.
	 */
	@Test
	void bookPaginationAndSorting() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Пагинация книг");
		createBook(token, "Альфа", "PUBLIC", tagId);
		createBook(token, "Бета", "PUBLIC", tagId);
		createBook(token, "Гамма", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books")
		  .param("page", "1")
		  .param("size", "2")
		  .param("sort", "title,asc")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.total").value(3))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.totalPages").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items.length()").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].title").value("Альфа"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[1].title").value("Бета"));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/books")
		  .param("page", "2")
		  .param("size", "2")
		  .param("sort", "title,asc")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].title").value("Гамма"));
	}

	/**
	 * Проверяет пагинацию и сортировку рецептов.
	 */
	@Test
	void recipePaginationAndSorting() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Пагинация рецептов");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);
		createRecipe(token, bookId, "Альфа");
		createRecipe(token, bookId, "Бета");
		createRecipe(token, bookId, "Гамма");

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes")
		  .param("bookId", String.valueOf(bookId))
		  .param("page", "1")
		  .param("size", "2")
		  .param("sort", "title,asc")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.total").value(3))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.totalPages").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items.length()").value(2))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].title").value("Альфа"))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[1].title").value("Бета"));

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/recipes")
		  .param("bookId", String.valueOf(bookId))
		  .param("page", "2")
		  .param("size", "2")
		  .param("sort", "title,asc")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items.length()").value(1))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.items[0].title").value("Гамма"));
	}

	/**
	 * Проверяет, что OpenAPI-документ доступен без авторизации.
	 */
	@Test
	void openApiDocsAreAvailable() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/v3/api-docs"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.openapi").exists());
	}

	/**
	 * Проверяет получение тега по идентификатору и 404 для неизвестного тега.
	 */
	@Test
	void tagByIdIsAvailable() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "По id");

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/tags/{id}", tagId))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(tagId))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("По id"));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/tags/{id}", 999999))
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	/**
	 * Проверяет, что невалидные path/query-параметры и sort дают 400, а не 500.
	 */
	@Test
	void invalidRequestParametersReturn400() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books/abc"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books").param("page", "abc"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books").param("sort", "unknown,asc"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/books").param("sort", "title,sideways"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/tags").param("limit", "abc"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/recipes").param("size", "abc"))
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());
	}

	/**
	 * Проверяет, что смена email/пароля требует текущий пароль,
	 * а старый JWT продолжает работать после смены email (subject = user.id).
	 */
	@Test
	void currentPasswordIsRequiredForCredentialChanges() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		String newEmail = uniqueEmail();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/users/me")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"email\":\"" + newEmail + "\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isBadRequest());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/users/me")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"email\":\"" + newEmail + "\",\"currentPassword\":\"wrong-password\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isForbidden());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/users/me")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"email\":\"" + newEmail + "\",\"currentPassword\":\"" + PASSWORD + "\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.email").value(newEmail));

		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/users/me").header("Authorization", "Bearer " + token))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.email").value(newEmail));
	}

	/**
	 * Проверяет, что несуществующие tagIds дают 404 и для книги, и для рецепта.
	 */
	@Test
	void invalidTagIdsAreRejected() throws Exception {
		String email = uniqueEmail();
		register(email);
		String token = login(email);
		long tagId = createTag(token, "Валидный");
		long bookId = createBook(token, "Книга", "PUBLIC", tagId);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/books")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"title\":\"Книга с плохим тегом\",\"tagIds\":[999999]}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/recipes")
		  .header("Authorization", "Bearer " + token)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("""
					{
					"title": "Рецепт с плохим тегом",
					"time": 30,
					"bookId": %d,
					"tagIds": [999999]
					}
					"""
		  	.formatted(bookId)
		  )
		 )
		 .andExpect(MockMvcResultMatchers.status().isNotFound());
	}

	/**
	 * Регистрирует пользователя и проверяет базовый ответ регистрации.
	 *
	 * @param email email нового пользователя
	 * @return результат запроса с телом {@code UserDTO}
	 */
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

	/**
	 * Выполняет логин и возвращает JWT из ответа.
	 *
	 * @param email email пользователя
	 * @return access-токен
	 */
	private String login(String email) throws Exception {
		return loginWithRefresh(email).token();
	}

	/**
	 * Выполняет логин и возвращает access-токен вместе с refresh-cookie.
	 *
	 * @param email email пользователя
	 * @return сессия пользователя
	 */
	private AuthSession loginWithRefresh(String email) throws Exception {
		MvcResult result = mockMvc
			.perform(loginRequest(email))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
		 .andReturn();
		Cookie refreshCookie = result.getResponse().getCookie("refresh_token");
		Assertions.assertNotNull(refreshCookie);
		return new AuthSession(read(result).get("token").asText(), refreshCookie);
	}

	/**
	 * Создаёт запрос на логин.
	 *
	 * @param email email пользователя
	 * @return построитель запроса
	 */
	private MockHttpServletRequestBuilder loginRequest(String email) {
		return MockMvcRequestBuilders
			.post("/api/auth/login")
		 .contentType(MediaType.APPLICATION_JSON)
		 .content("""
					{
					"email": "%s",
					"password": "%s"
					}
					"""
		 	.formatted(email, PASSWORD)
		 );
	}

	/**
	 * Создаёт тег и возвращает его идентификатор.
	 *
	 * @param token JWT авторизованного пользователя
	 * @param title название тега
	 * @return идентификатор тега
	 */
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

	/**
	 * Создаёт ингредиент и возвращает его идентификатор.
	 *
	 * @param token JWT авторизованного пользователя
	 * @param name название ингредиента
	 * @return идентификатор ингредиента
	 */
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

	/**
	 * Возвращает идентификатор первой категории из справочника.
	 *
	 * @return идентификатор категории
	 */
	private long firstCategoryId() throws Exception {
		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders.get("/api/categories"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").isNumber())
		 .andReturn();
		return read(result).get(0).get("id").asLong();
	}

	/**
	 * Создаёт книгу с тегом и возвращает её идентификатор.
	 *
	 * @param token JWT авторизованного пользователя
	 * @param title название книги
	 * @param visibility видимость книги
	 * @param tagId идентификатор тега
	 * @return идентификатор книги
	 */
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

	/**
	 * Создаёт минимальный рецепт и возвращает его идентификатор.
	 *
	 * @param token JWT авторизованного пользователя
	 * @param bookId идентификатор книги
	 * @param title название рецепта
	 * @return идентификатор рецепта
	 */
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

	/**
	 * Создаёт рецепт со всеми необязательными полями для проверки PATCH.
	 *
	 * @param token JWT авторизованного пользователя
	 * @param bookId идентификатор книги
	 * @param categoryId идентификатор категории
	 * @param tagId идентификатор тега
	 * @param ingredientId идентификатор ингредиента
	 * @return результат запроса с телом {@code RecipeDTO}
	 */
	private MvcResult createFullRecipe(
			String token,
			long bookId,
			long categoryId,
			long tagId,
			long ingredientId
	) throws Exception {
		return mockMvc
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
		 .andReturn();
	}

	/**
	 * Генерирует уникальный email для изоляции тестовых данных.
	 *
	 * @return уникальный email
	 */
	private String uniqueEmail() {
		return "user-" + UUID.randomUUID() + "@example.com";
	}

	/**
	 * Читает тело ответа MockMvc как JSON.
	 *
	 * @param result результат запроса
	 * @return JSON-дерево ответа
	 */
	private JsonNode read(MvcResult result) throws Exception {
		return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
	}

	/**
	 * Пара access-токена и refresh-cookie, полученная при логине.
	 *
	 * @param token access-токен
	 * @param refreshCookie refresh-cookie
	 */
	private record AuthSession(String token, Cookie refreshCookie) {}
}
