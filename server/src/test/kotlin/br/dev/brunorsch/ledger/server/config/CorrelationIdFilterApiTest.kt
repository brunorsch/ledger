package br.dev.brunorsch.ledger.server.config

import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.hamcrest.Matchers.matchesPattern
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

class CorrelationIdFilterApiTest : SuporteApiTest() {

	@Nested
	inner class DoFilterInternal {

		@Test
		fun deveGerarCorrelationIdNaRespostaQuandoHeaderNaoVier() {
			mockMvc.get("/api/v1/ping") { comAutorizacao() }
				.andExpect {
					header { string(CorrelationIdFilter.HEADER_CORRELATION_ID, matchesPattern(UUID_REGEX)) }
				}
		}
	}

	companion object {
		private const val UUID_REGEX = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
	}
}
