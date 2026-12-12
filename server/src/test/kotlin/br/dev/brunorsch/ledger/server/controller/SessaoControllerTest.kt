package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.exception.RevogacaoSessaoIndisponivelException
import br.dev.brunorsch.ledger.server.service.SessaoService
import br.dev.brunorsch.ledger.server.suporte.SuporteControllerTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.ninjasquad.springmockk.MockkBean
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.verify
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.post

@WebMvcTest(SessaoController::class)
class SessaoControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var sessaoService: SessaoService

	@Nested
	inner class Sair {

		@Test
		fun deveRevogarAsSessoesDoUidDoTokenERetornar204() {
			every { sessaoService.revogar(TokenTestes.UID_PADRAO) } just Runs

			mockMvc.post("/api/v1/logout") { comAutorizacao() }
				.andExpect { status { isNoContent() } }

			verify(exactly = 1) { sessaoService.revogar(TokenTestes.UID_PADRAO) }
		}

		@Test
		fun deveRetornar503ComMensagemQuandoRevogacaoEstiverIndisponivel() {
			every { sessaoService.revogar(any()) } throws RevogacaoSessaoIndisponivelException()

			mockMvc.post("/api/v1/logout") { comAutorizacao() }
				.andExpect { status { isServiceUnavailable() } }
				.andExpect {
					jsonPath("$.mensagem") {
						value("Revogação de sessões indisponível: a credencial do Firebase Admin não está configurada")
					}
				}
		}

		@Test
		fun deveRetornar401SemRevogarQuandoNaoHouverToken() {
			mockMvc.post("/api/v1/logout")
				.andExpect { status { isUnauthorized() } }

			verify(exactly = 0) { sessaoService.revogar(any()) }
		}
	}
}
