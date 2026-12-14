package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.service.ParametrosPadraoService
import br.dev.brunorsch.ledger.server.suporte.SuporteControllerTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.put
import java.math.BigDecimal

@WebMvcTest(ParametrosPadraoController::class)
class ParametrosPadraoControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var parametrosPadraoService: ParametrosPadraoService

	@Nested
	inner class Obter {

		@Test
		fun deveRetornar200ComPercentuaisETetosComoString() {
			every { parametrosPadraoService.obter(USUARIO_ID) } returns ParametrosCalculoFixture.parametrosCalculo()

			mockMvc.get("/api/v1/parametros-padrao") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.versaoEsquema") { value(1) } }
				.andExpect { jsonPath("$.percentuais.essenciais") { value(0.5) } }
				.andExpect { jsonPath("$.percentuais.lazer") { value(0.3) } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.tetos.lazer") { value("700.00") } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.get("/api/v1/parametros-padrao")
				.andExpect { status { isUnauthorized() } }
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveRetornar200ComOsParametrosAlteradosQuandoCorpoForValido() {
			val parametros = slot<ParametrosCalculo>()
			every { parametrosPadraoService.alterar(USUARIO_ID, capture(parametros)) } answers { secondArg() }

			mockMvc.put("/api/v1/parametros-padrao") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.percentuais.essenciais") { value(0.4) } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("900.00") } }
				.andExpect { jsonPath("$.tetos.lazer") { value("400.00") } }

			assertThat(parametros.captured.percentuais.lazer).isEqualByComparingTo(BigDecimal("0.20"))
			assertThat(parametros.captured.tetos.essenciais).isEqualByComparingTo(Dinheiro("900.00"))
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(
			strings = [
				"",
				"""{"versaoEsquema":1,"tetos":{"essenciais":"900.00","lazer":"400.00"}}""",
				"""{"versaoEsquema":1,"percentuais":{"essenciais":0.40,"lazer":0.20},"tetos":{"essenciais":"abc","lazer":"400.00"}}""",
				"""{"versaoEsquema":1,"percentuais":{"essenciais":0.40,"lazer":0.20},"tetos":{"essenciais":"-900.00","lazer":"400.00"}}""",
			],
		)
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.put("/api/v1/parametros-padrao") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }

			verify(exactly = 0) { parametrosPadraoService.alterar(any(), any()) }
		}

		@Test
		fun deveRetornar400ComAMensagemDaValidacaoQuandoServiceRejeitarOsParametros() {
			val mensagem = "A soma de percentuais.essenciais e percentuais.lazer não pode passar de 1 (100%)"
			every { parametrosPadraoService.alterar(USUARIO_ID, any()) } throws ValidacaoException(mensagem)

			mockMvc.put("/api/v1/parametros-padrao") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value(mensagem) } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.put("/api/v1/parametros-padrao") {
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isUnauthorized() } }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID

		const val PARAMETROS_VALIDOS = """{"versaoEsquema":1,"percentuais":{"essenciais":0.40,"lazer":0.20},"tetos":{"essenciais":"900.00","lazer":"400.00"}}"""
	}
}
