package br.dev.brunorsch.ledger.server

import br.dev.brunorsch.ledger.server.suporte.SuportePostgres
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

@SpringBootTest
@AutoConfigureMockMvc
class SessaoSemCredencialApiTest : SuportePostgres() {

	@Autowired
	lateinit var mockMvc: MockMvc

	@Test
	fun deveRetornar503QuandoCredencialDoFirebaseNaoEstiverConfigurada() {
		mockMvc.post("/api/v1/logout") { comAutorizacao() }
			.andExpect { status { isServiceUnavailable() } }
			.andExpect { jsonPath("$.mensagem") { isNotEmpty() } }
	}
}
