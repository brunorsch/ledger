package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.TipoLancamento
import br.dev.brunorsch.ledger.server.dto.AlterarLancamentoRequest
import br.dev.brunorsch.ledger.server.dto.CriarLancamentoRequest
import br.dev.brunorsch.ledger.server.exception.LancamentoNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.MesNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.service.LancamentoService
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
import java.time.Instant

@WebMvcTest(LancamentoController::class)
class LancamentoControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var lancamentoService: LancamentoService

	private val mesId = MesFixture.ID_PUBLICO

	@Nested
	inner class Criar {

		@Test
		fun deveRetornar201ComADespesaCriadaEValorComoString() {
			val request = slot<CriarLancamentoRequest>()
			every { lancamentoService.criar(mesId, USUARIO_ID, capture(request)) } returns
				LancamentoFixture.despesa(valor = Dinheiro("250.00"), pago = true, pagoEm = Instant.parse("2026-10-02T09:30:00Z"))

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"tipo":"DESPESA","descricao":"Conta de luz","valor":"250.00","pago":true,"pagoEm":"2026-10-02T09:30:00Z"}"""
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.tipo") { value("DESPESA") } }
				.andExpect { jsonPath("$.valor") { value("250.00") } }
				.andExpect { jsonPath("$.pago") { value(true) } }
				.andExpect { jsonPath("$.pagoEm") { value("2026-10-02T09:30:00Z") } }

			assertThat(request.captured.tipo).isEqualTo(TipoLancamento.DESPESA)
			assertThat(request.captured.valor).isEqualByComparingTo(Dinheiro("250.00"))
			assertThat(request.captured.pagoEm).isEqualTo(Instant.parse("2026-10-02T09:30:00Z"))
		}

		@Test
		fun deveRetornarReceitaSemCamposDePagamento() {
			every { lancamentoService.criar(mesId, USUARIO_ID, any()) } returns LancamentoFixture.receita()

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(LancamentoFixture.criarReceitaRequest())
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.tipo") { value("RECEITA") } }
				.andExpect { jsonPath("$.valor") { value("5000.00") } }
				.andExpect { jsonPath("$.pago") { doesNotExist() } }
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(
			strings = [
				"",
				"""{"descricao":"Conta de luz","valor":"250.00"}""",
				"""{"tipo":"OUTRO","descricao":"Conta de luz","valor":"250.00"}""",
				"""{"tipo":"DESPESA","valor":"250.00"}""",
				"""{"tipo":"DESPESA","descricao":"Conta de luz"}""",
				"""{"tipo":"DESPESA","descricao":"Conta de luz","valor":"abc"}""",
				"""{"tipo":"DESPESA","descricao":"Conta de luz","valor":"-250.00"}""",
				"""{"tipo":"DESPESA","descricao":"Conta de luz","valor":"250.00","pagoEm":"ontem"}""",
			],
		)
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }

			verify(exactly = 0) { lancamentoService.criar(any(), any(), any()) }
		}

		@Test
		fun deveRetornar400ComAMensagemDaValidacaoQuandoServiceRejeitarOValor() {
			every { lancamentoService.criar(mesId, USUARIO_ID, any()) } throws ValidacaoException("valor deve ser maior que zero: 0.00")

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(LancamentoFixture.criarDespesaRequest(valor = Dinheiro("0.00")))
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("valor deve ser maior que zero: 0.00") } }
		}

		@Test
		fun deveRetornar404ComMensagemQuandoMesNaoForEncontrado() {
			every { lancamentoService.criar(mesId, USUARIO_ID, any()) } throws MesNaoEncontradoException()

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(LancamentoFixture.criarDespesaRequest())
			}
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Mês não encontrado para o usuário atual") } }
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveRetornarOsLancamentosDoMes() {
			every { lancamentoService.listar(mesId, USUARIO_ID) } returns listOf(LancamentoFixture.receita(), LancamentoFixture.despesa())

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$[0].tipo") { value("RECEITA") } }
				.andExpect { jsonPath("$[1].tipo") { value("DESPESA") } }
				.andExpect { jsonPath("$[1].valor") { value("250.00") } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.get("/api/v1/meses/$mesId/lancamentos")
				.andExpect { status { isUnauthorized() } }
		}
	}

	@Nested
	inner class Alterar {

		private val id = LancamentoFixture.ID_PUBLICO_DESPESA

		@Test
		fun deveRetornar200ComOLancamentoAlterado() {
			val request = slot<AlterarLancamentoRequest>()
			every { lancamentoService.alterar(id, USUARIO_ID, capture(request)) } returns LancamentoFixture.despesa(valor = Dinheiro("300.00"))

			mockMvc.patch("/api/v1/lancamentos/$id") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"valor":"300.00"}"""
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.valor") { value("300.00") } }

			assertThat(request.captured.valor!!).isEqualByComparingTo(Dinheiro("300.00"))
			assertThat(request.captured.pago).isNull()
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(strings = ["", """{"valor":"abc"}""", """{"valor":"-1.00"}""", """{"pago":"talvez"}"""])
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.patch("/api/v1/lancamentos/$id") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }

			verify(exactly = 0) { lancamentoService.alterar(any(), any(), any()) }
		}

		@Test
		fun deveRetornar404ComMensagemQuandoLancamentoNaoForEncontrado() {
			every { lancamentoService.alterar(id, USUARIO_ID, any()) } throws LancamentoNaoEncontradoException()

			mockMvc.patch("/api/v1/lancamentos/$id") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"pago":true}"""
			}
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Lançamento não encontrado para o usuário atual") } }
		}
	}

	@Nested
	inner class Remover {

		private val id = LancamentoFixture.ID_PUBLICO_DESPESA

		@Test
		fun deveRetornar204QuandoLancamentoForRemovido() {
			every { lancamentoService.remover(id, USUARIO_ID) } just Runs

			mockMvc.delete("/api/v1/lancamentos/$id") { comAutorizacao() }
				.andExpect { status { isNoContent() } }
		}

		@Test
		fun deveRetornar404QuandoLancamentoNaoForEncontrado() {
			every { lancamentoService.remover(id, USUARIO_ID) } throws LancamentoNaoEncontradoException()

			mockMvc.delete("/api/v1/lancamentos/$id") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID
	}
}
