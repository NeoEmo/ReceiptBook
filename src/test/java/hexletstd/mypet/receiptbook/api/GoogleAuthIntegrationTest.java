package hexletstd.mypet.receiptbook.api;

import hexletstd.mypet.receiptbook.dto.user.UserCreateDTO;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.UserIdentityRepository;
import hexletstd.mypet.receiptbook.repository.UserRepository;
import hexletstd.mypet.receiptbook.service.UserService;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Интеграционные тесты Google-входа с мок-декодером ID token.
 */
@SpringBootTest(properties = "app.auth.google.client-id=test-client-id")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GoogleAuthIntegrationTest {
	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private UserIdentityRepository userIdentityRepository;
	@Autowired
	private UserService userService;
	@MockitoBean(name = "googleJwtDecoder")
	private JwtDecoder googleJwtDecoder;

	/**
	 * Проверяет, что публичный конфиг отдаёт client id.
	 */
	@Test
	void providersExposeClientId() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/auth/providers"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.google.clientId").value("test-client-id"));
	}

	/**
	 * Проверяет создание passwordless-пользователя через Google.
	 */
	@Test
	void googleLoginCreatesPasswordlessUser() throws Exception {
		String email = uniqueEmail();
		stubGoogleToken("google-sub-new", email, true);

		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/google")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"idToken\":\"google-id-token\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
		 .andReturn();

		String accessToken = read(result).get("token").asText();
		User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
		Assertions.assertNull(user.getPasswordDigest());
		Assertions.assertTrue(userIdentityRepository
			.findByProviderAndSubject("GOOGLE", "google-sub-new")
		 .isPresent()
		);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/users/me")
		  .header("Authorization", "Bearer " + accessToken))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.email").value(email))
		 .andExpect(MockMvcResultMatchers.jsonPath("$.hasPassword").value(false));
	}

	/**
	 * Проверяет, что passwordless-пользователь может задать пароль без currentPassword.
	 */
	@Test
	void googleUserCanSetPasswordWithoutCurrentPassword() throws Exception {
		String email = uniqueEmail();
		stubGoogleToken("google-sub-set-password", email, true);

		MvcResult login = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/google")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"idToken\":\"google-id-token\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andReturn();
		String accessToken = read(login).get("token").asText();

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.patch("/api/users/me")
		  .header("Authorization", "Bearer " + accessToken)
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"password\":\"newpassword123\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.hasPassword").value(true));
	}

	/**
	 * Проверяет привязку Google к существующему аккаунту по verified email.
	 */
	@Test
	void googleLoginLinksExistingUser() throws Exception {
		String email = uniqueEmail();
		UserCreateDTO create = new UserCreateDTO();
		create.setFullName("Existing User");
		create.setEmail(email);
		create.setPassword("password123");
		Long existingId = userService.register(create).getId();
		stubGoogleToken("google-sub-existing", email, true);

		MvcResult result = mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/google")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"idToken\":\"google-id-token\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andReturn();

		User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
		Assertions.assertEquals(existingId, user.getId());
		Assertions.assertNotNull(user.getPasswordDigest());
		Assertions.assertTrue(userIdentityRepository
			.findByProviderAndSubject("GOOGLE", "google-sub-existing")
		 .isPresent()
		);

		String accessToken = read(result).get("token").asText();
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.get("/api/users/me")
		  .header("Authorization", "Bearer " + accessToken))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.hasPassword").value(true));
	}

	/**
	 * Проверяет, что неподтверждённый email отклоняется.
	 */
	@Test
	void googleLoginRejectsUnverifiedEmail() throws Exception {
		stubGoogleToken("google-sub-unverified", uniqueEmail(), false);

		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/google")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"idToken\":\"google-id-token\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isUnauthorized());
	}

	private void stubGoogleToken(String subject, String email, boolean emailVerified) {
		Jwt jwt = Jwt
			.withTokenValue("google-id-token")
		 .header("alg", "none")
		 .claim("sub", subject)
		 .claim("email", email)
		 .claim("email_verified", emailVerified)
		 .claim("name", "Google User")
		 .build();
		Mockito.when(googleJwtDecoder.decode("google-id-token")).thenReturn(jwt);
	}

	private String uniqueEmail() {
		return "google-" + UUID.randomUUID() + "@example.com";
	}

	private JsonNode read(MvcResult result) throws Exception {
		return objectMapper.readTree(result.getResponse().getContentAsString());
	}
}
