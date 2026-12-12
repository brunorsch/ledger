package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.suporte.SuporteControllerTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.get

@WebMvcTest(PingController::class)
class PingControllerTest : SuporteControllerTest() {

	@Nested
	inner class Ping {

		@Test
		fun deveRetornarStatusOkQuandoAutenticado() {
			mockMvc.get("/api/v1/ping") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.status") { value("ok") } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.get("/api/v1/ping")
				.andExpect { status { isUnauthorized() } }
		}
	}
}
