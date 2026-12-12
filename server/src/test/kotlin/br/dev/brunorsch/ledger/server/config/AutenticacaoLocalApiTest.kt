package br.dev.brunorsch.ledger.server.config

import br.dev.brunorsch.ledger.server.service.UsuarioAutenticadoService
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import org.junit.jupiter.api.Test
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional

/** No perfil `local` a API dispensa token e identifica o usuário pelo header `X-Usuario-Id`. */
@ActiveProfiles("local")
@Transactional
class AutenticacaoLocalApiTest : SuporteApiTest() {

	@Test
	fun deveAceitarRequestSemTokenQuandoVierOHeaderDoUsuario() {
		mockMvc.get("/api/v1/gastos-fixos") { header(UsuarioAutenticadoService.HEADER_USUARIO_ID, "1") }
			.andExpect { status { isOk() } }
	}

	@Test
	fun deveUsarOUsuarioSementeQuandoHeaderNaoVier() {
		mockMvc.get("/api/v1/gastos-fixos")
			.andExpect { status { isOk() } }
	}
}
