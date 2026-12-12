package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.dto.AlterarGastoFixoRequest
import br.dev.brunorsch.ledger.server.dto.CriarGastoFixoRequest
import br.dev.brunorsch.ledger.server.exception.GastoFixoNaoEncontradoException
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.service.GastoFixoService
import br.dev.brunorsch.ledger.server.suporte.SuporteControllerTest
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.ninjasquad.springmockk.MockkBean
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post

@WebMvcTest(GastoFixoController::class)
class GastoFixoControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var gastoFixoService: GastoFixoService

	@Nested
	inner class Criar {

		@Test
		fun deveRetornar201ComOGastoFixoCriadoEValorComoString() {
			val request = slot<CriarGastoFixoRequest>()
			every { gastoFixoService.criar(USUARIO_ID, capture(request)) } returns GastoFixoFixture.gastoFixo()

			mockMvc.post("/api/v1/gastos-fixos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"descricao":"Aluguel","valorPadrao":"1500.00"}"""
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.id") { value(GastoFixoFixture.ID_PUBLICO.toString()) } }
				.andExpect { jsonPath("$.valorPadrao") { value("1500.00") } }
				.andExpect { jsonPath("$.ativo") { value(true) } }

			assertThat(request.captured.valorPadrao).isEqualByComparingTo(Dinheiro("1500.00"))
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(
			strings = [
				"",
				"""{"valorPadrao":"1500.00"}""",
				"""{"descricao":"Aluguel"}""",
				"""{"descricao":"Aluguel","valorPadrao":null}""",
				"""{"descricao":"Aluguel","valorPadrao":"abc"}""",
				"""{"descricao":"Aluguel","valorPadrao":"-1500.00"}""",
			],
		)
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.post("/api/v1/gastos-fixos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }

			verify(exactly = 0) { gastoFixoService.criar(any(), any()) }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.post("/api/v1/gastos-fixos") {
				contentType = MediaType.APPLICATION_JSON
				content = json(GastoFixoFixture.criarRequest())
			}
				.andExpect { status { isUnauthorized() } }
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveRetornarOsGastosFixosDoUsuario() {
			every { gastoFixoService.listar(USUARIO_ID) } returns listOf(GastoFixoFixture.gastoFixo(descricao = "Aluguel"))

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
				.andExpect { jsonPath("$[0].valorPadrao") { value("1500.00") } }
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveRetornar200ComOGastoFixoAlterado() {
			val request = slot<AlterarGastoFixoRequest>()
			every { gastoFixoService.alterar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID, capture(request)) } returns
				GastoFixoFixture.gastoFixo(valorPadrao = Dinheiro("1600.00"))

			mockMvc.patch("/api/v1/gastos-fixos/${GastoFixoFixture.ID_PUBLICO}") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"valorPadrao":"1600.00"}"""
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.valorPadrao") { value("1600.00") } }

			assertThat(request.captured.valorPadrao!!).isEqualByComparingTo(Dinheiro("1600.00"))
			assertThat(request.captured.descricao).isNull()
		}

		@Test
		fun deveRetornar400QuandoValorPadraoForInvalido() {
			mockMvc.patch("/api/v1/gastos-fixos/${GastoFixoFixture.ID_PUBLICO}") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"valorPadrao":"abc"}"""
			}
				.andExpect { status { isBadRequest() } }
		}

		@Test
		fun deveRetornar400QuandoIdNaoForUuid() {
			mockMvc.patch("/api/v1/gastos-fixos/nao-e-uuid") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"ativo":false}"""
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }
		}

		@Test
		fun deveRetornar404ComMensagemQuandoGastoFixoNaoForEncontrado() {
			every { gastoFixoService.alterar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID, any()) } throws GastoFixoNaoEncontradoException()

			mockMvc.patch("/api/v1/gastos-fixos/${GastoFixoFixture.ID_PUBLICO}") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"ativo":false}"""
			}
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Gasto fixo não encontrado para o usuário atual") } }
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveRetornar204QuandoGastoFixoForDesativado() {
			every { gastoFixoService.remover(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) } just Runs

			mockMvc.delete("/api/v1/gastos-fixos/${GastoFixoFixture.ID_PUBLICO}") { comAutorizacao() }
				.andExpect { status { isNoContent() } }
		}

		@Test
		fun deveRetornar404QuandoGastoFixoNaoForEncontrado() {
			every { gastoFixoService.remover(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) } throws GastoFixoNaoEncontradoException()

			mockMvc.delete("/api/v1/gastos-fixos/${GastoFixoFixture.ID_PUBLICO}") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID
	}
}
