package br.dev.brunorsch.ledger.server.exception

import br.dev.brunorsch.ledger.server.config.CorrelationIdFilter
import br.dev.brunorsch.ledger.server.controller.MesController
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.service.MesService
import br.dev.brunorsch.ledger.server.suporte.SuporteControllerTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.get

/** Tratamentos transversais do handler; os específicos de cada recurso ficam nos testes dos controllers. */
@WebMvcTest(MesController::class)
class ApiExceptionHandlerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var mesService: MesService

	@Nested
	inner class TratarErroInterno {

		@Test
		fun deveRetornar500ComMensagemGenericaECorrelationIdQuandoOcorrerErroInesperado() {
			every { mesService.obterUltimo(MesFixture.USUARIO_ID) } throws IllegalStateException("detalhe interno")

			mockMvc.get("/api/v1/meses/ultimo") {
				comAutorizacao()
				header(CorrelationIdFilter.HEADER_CORRELATION_ID, "correlacao-teste")
			}
				.andExpect { status { isInternalServerError() } }
				.andExpect { jsonPath("$.mensagem") { value("Erro interno") } }
				.andExpect { jsonPath("$.correlationId") { value("correlacao-teste") } }
		}
	}

	@Nested
	inner class TratarUsuarioNaoEncontrado {

		@Test
		fun deveRetornar401ComMensagemQuandoUsuarioAutenticadoNaoExistir() {
			every { usuarioAutenticadoService.resolver(any()) } throws UsuarioNaoEncontradoException(99L)

			mockMvc.get("/api/v1/meses/ultimo") { comAutorizacao() }
				.andExpect { status { isUnauthorized() } }
				.andExpect { jsonPath("$.mensagem") { value("Usuário do header X-Usuario-Id não encontrado: 99") } }
		}
	}

	@Nested
	inner class TratarRecursoNaoEncontrado {

		@Test
		fun deveRetornar404ComMensagemQuandoRotaNaoExistir() {
			mockMvc.get("/api/v1/inexistente") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Recurso não encontrado") } }
		}
	}
}
