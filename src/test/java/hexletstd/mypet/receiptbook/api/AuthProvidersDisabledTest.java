package hexletstd.mypet.receiptbook.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

/**
 * Проверяет поведение Google-входа, когда client id не настроен.
 */
@SpringBootTest(properties = "app.auth.google.client-id=")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthProvidersDisabledTest {
	@Autowired
	private MockMvc mockMvc;

	/**
	 * Провайдер не отдаётся, если client id пуст.
	 */
	@Test
	void providersHideGoogle() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders.get("/api/auth/providers"))
		 .andExpect(MockMvcResultMatchers.status().isOk())
		 .andExpect(MockMvcResultMatchers.jsonPath("$.google").doesNotExist());
	}

	/**
	 * Google-вход отвечает 503, если интеграция не настроена.
	 */
	@Test
	void googleLoginIsUnavailable() throws Exception {
		mockMvc
			.perform(MockMvcRequestBuilders
		 	.post("/api/auth/google")
		  .contentType(MediaType.APPLICATION_JSON)
		  .content("{\"idToken\":\"token\"}")
		 )
		 .andExpect(MockMvcResultMatchers.status().isServiceUnavailable());
	}
}
