package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

class PingApiTest : SuporteApiTest() {

	@Nested
	inner class Ping {

		@Test
		fun deveRetornarStatusOk() {
			mockMvc.get("/api/v1/ping") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.status") { value("ok") } }
		}
	}
}
