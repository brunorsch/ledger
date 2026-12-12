package br.dev.brunorsch.ledger.server

import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

class HealthCheckApiTest : SuporteApiTest() {

	@Test
	fun deveRetornarUpSemTokenQuandoBancoEstiverDisponivel() {
		mockMvc.get("/actuator/health")
			.andExpect { status { isOk() } }
			.andExpect { jsonPath("$.status") { value("UP") } }
	}
}
