package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.DistribuicaoSobras
import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.dto.AlterarAlternanciasRequest
import br.dev.brunorsch.ledger.server.dto.AlternanciasResponse
import br.dev.brunorsch.ledger.server.dto.CriarMesRequest
import br.dev.brunorsch.ledger.server.dto.MesSumarioResponse
import br.dev.brunorsch.ledger.server.exception.MesJaExisteException
import br.dev.brunorsch.ledger.server.exception.MesNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.service.MesService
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
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import java.math.BigDecimal
import java.time.LocalDate

@WebMvcTest(MesController::class)
class MesControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var mesService: MesService

	private val mes = MesFixture.mes()

	@Nested
	inner class Criar {

		@Test
		fun deveRetornar201ComOMesCriadoEValoresMonetariosComoString() {
			val request = slot<CriarMesRequest>()
			every { mesService.criar(capture(request), USUARIO_ID) } returns mes

			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = CORPO_VALIDO
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.id") { value(mes.idPublico.toString()) } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.lazer") { value("700.00") } }
				.andExpect { jsonPath("$.alternarInvestir") { value(true) } }

			assertThat(request.captured.mesReferencia).isEqualTo(LocalDate.of(2026, 10, 1))
			assertThat(request.captured.parametrosCalculo.percentuais.essenciais).isEqualByComparingTo(BigDecimal("0.50"))
			assertThat(request.captured.parametrosCalculo.tetos.essenciais).isEqualByComparingTo(Dinheiro("1300.00"))
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(
			strings = [
				"",
				"""{"parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"1300.00","lazer":"700.00"}}}""",
				"""{"mesReferencia":"2026-13-01","parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"1300.00","lazer":"700.00"}}}""",
				"""{"mesReferencia":"2026-10-01"}""",
				"""{"mesReferencia":"2026-10-01","parametrosCalculo":{"versaoEsquema":1,"tetos":{"essenciais":"1300.00","lazer":"700.00"}}}""",
				"""{"mesReferencia":"2026-10-01","parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"abc","lazer":"700.00"}}}""",
				"""{"mesReferencia":"2026-10-01","parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"-1300.00","lazer":"700.00"}}}""",
				"""{"mesReferencia":"2026-10-01","parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"1300.00","lazer":"700.00"}},"alternarLazer":"talvez"}""",
			],
		)
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }

			verify(exactly = 0) { mesService.criar(any(), any()) }
		}

		@Test
		fun deveRetornar400ComAMensagemDaValidacaoQuandoServiceRejeitarOsParametros() {
			val mensagem = "A soma de percentuais.essenciais e percentuais.lazer não pode passar de 1 (100%)"
			every { mesService.criar(any(), USUARIO_ID) } throws ValidacaoException(mensagem)

			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = CORPO_VALIDO
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value(mensagem) } }
		}

		@Test
		fun deveRetornar409ComMensagemQuandoMesJaExistir() {
			every { mesService.criar(any(), USUARIO_ID) } throws MesJaExisteException("2026-10-01")

			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = CORPO_VALIDO
			}
				.andExpect { status { isConflict() } }
				.andExpect { jsonPath("$.mensagem") { value("mês já existe para a referência: 2026-10-01") } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.post("/api/v1/meses") {
				contentType = MediaType.APPLICATION_JSON
				content = CORPO_VALIDO
			}
				.andExpect { status { isUnauthorized() } }
		}
	}

	@Nested
	inner class ObterPorId {

		@Test
		fun deveRetornarOMes() {
			every { mesService.obterPorIdPublico(mes.idPublico, USUARIO_ID) } returns mes

			mockMvc.get("/api/v1/meses/${mes.idPublico}") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.id") { value(mes.idPublico.toString()) } }
		}

		@Test
		fun deveRetornar404ComMensagemQuandoMesNaoForEncontrado() {
			every { mesService.obterPorIdPublico(mes.idPublico, USUARIO_ID) } throws MesNaoEncontradoException()

			mockMvc.get("/api/v1/meses/${mes.idPublico}") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Mês não encontrado para o usuário atual") } }
		}

		@Test
		fun deveRetornar400QuandoIdNaoForUuid() {
			mockMvc.get("/api/v1/meses/nao-e-uuid") { comAutorizacao() }
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }
		}
	}

	@Nested
	inner class ObterUltimo {

		@Test
		fun deveRetornarOMesMaisRecente() {
			every { mesService.obterUltimo(USUARIO_ID) } returns mes

			mockMvc.get("/api/v1/meses/ultimo") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
		}
	}

	@Nested
	inner class ObterPorReferencia {

		@Test
		fun deveRetornarOMesDaReferencia() {
			every { mesService.obterPorReferencia("2026-10", USUARIO_ID) } returns mes

			mockMvc.get("/api/v1/meses?referencia=2026-10") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
		}

		@Test
		fun deveRetornar400ComMensagemQuandoReferenciaForInvalida() {
			every { mesService.obterPorReferencia("outubro", USUARIO_ID) } throws
				ValidacaoException("referencia deve estar no formato YYYY-MM: outubro")

			mockMvc.get("/api/v1/meses?referencia=outubro") { comAutorizacao() }
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("referencia deve estar no formato YYYY-MM: outubro") } }
		}

		@Test
		fun deveRetornar400QuandoReferenciaEstiverAusente() {
			mockMvc.get("/api/v1/meses") { comAutorizacao() }
				.andExpect { status { isBadRequest() } }

			verify(exactly = 0) { mesService.obterPorReferencia(any(), any()) }
		}
	}

	@Nested
	inner class ObterSumario {

		@Test
		fun deveRetornarSumarioEDistribuicaoComValoresComoString() {
			every { mesService.obterSumario(mes.idPublico, USUARIO_ID) } returns MesSumarioResponse(
				receitas = Dinheiro("5000.00"),
				despesas = Dinheiro("250.00"),
				aPagar = Dinheiro("250.00"),
				restante = Dinheiro("4750.00"),
				distribuicao = DistribuicaoSobras.calcular(
					restante = Dinheiro("4750.00"),
					parametros = mes.parametrosCalculo,
					investir = true,
					lazer = true,
				),
			)

			mockMvc.get("/api/v1/meses/${mes.idPublico}/sumario") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.receitas") { value("5000.00") } }
				.andExpect { jsonPath("$.restante") { value("4750.00") } }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("2750.00") } }
				.andExpect { jsonPath("$.distribuicao.deficit") { value("0.00") } }
		}
	}

	@Nested
	inner class AlterarAlternancias {

		@Test
		fun deveRetornarAsAlternanciasAlteradas() {
			val request = slot<AlterarAlternanciasRequest>()
			every { mesService.alterarAlternancias(mes.idPublico, USUARIO_ID, capture(request)) } returns
				AlternanciasResponse(alternarInvestir = true, alternarLazer = false)

			mockMvc.patch("/api/v1/meses/${mes.idPublico}/alternancias") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"alternarLazer":false}"""
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.alternarLazer") { value(false) } }

			assertThat(request.captured.alternarLazer).isFalse()
			assertThat(request.captured.alternarInvestir).isNull()
		}

		@ParameterizedTest(name = "corpo {0}")
		@ValueSource(strings = ["", """{"alternarLazer":"talvez"}"""])
		fun deveRetornar400SemChamarServiceQuandoCorpoForInvalido(corpo: String) {
			mockMvc.patch("/api/v1/meses/${mes.idPublico}/alternancias") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }

			verify(exactly = 0) { mesService.alterarAlternancias(any(), any(), any()) }
		}
	}

	@Nested
	inner class AlterarParametrosCalculo {

		@Test
		fun deveRetornar200ComOMesAlteradoEValoresMonetariosComoString() {
			val parametros = slot<ParametrosCalculo>()
			every { mesService.alterarParametrosCalculo(mes.idPublico, USUARIO_ID, capture(parametros)) } answers {
				mes.copy(parametrosCalculo = thirdArg())
			}

			mockMvc.put("/api/v1/meses/${mes.idPublico}/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.id") { value(mes.idPublico.toString()) } }
				.andExpect { jsonPath("$.parametrosCalculo.percentuais.essenciais") { value(0.4) } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("900.00") } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.lazer") { value("400.00") } }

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
			mockMvc.put("/api/v1/meses/${mes.idPublico}/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = corpo
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value("Requisição inválida") } }

			verify(exactly = 0) { mesService.alterarParametrosCalculo(any(), any(), any()) }
		}

		@Test
		fun deveRetornar400ComAMensagemDaValidacaoQuandoServiceRejeitarOsParametros() {
			val mensagem = "A soma de percentuais.essenciais e percentuais.lazer não pode passar de 1 (100%)"
			every { mesService.alterarParametrosCalculo(mes.idPublico, USUARIO_ID, any()) } throws ValidacaoException(mensagem)

			mockMvc.put("/api/v1/meses/${mes.idPublico}/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isBadRequest() } }
				.andExpect { jsonPath("$.mensagem") { value(mensagem) } }
		}

		@Test
		fun deveRetornar404ComMensagemQuandoMesNaoForEncontrado() {
			every { mesService.alterarParametrosCalculo(mes.idPublico, USUARIO_ID, any()) } throws MesNaoEncontradoException()

			mockMvc.put("/api/v1/meses/${mes.idPublico}/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Mês não encontrado para o usuário atual") } }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.put("/api/v1/meses/${mes.idPublico}/parametros-calculo") {
				contentType = MediaType.APPLICATION_JSON
				content = PARAMETROS_VALIDOS
			}
				.andExpect { status { isUnauthorized() } }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID

		const val PARAMETROS_VALIDOS = """{"versaoEsquema":1,"percentuais":{"essenciais":0.40,"lazer":0.20},"tetos":{"essenciais":"900.00","lazer":"400.00"}}"""

		const val CORPO_VALIDO = """{"mesReferencia":"2026-10-01","parametrosCalculo":{"versaoEsquema":1,"percentuais":{"essenciais":0.50,"lazer":0.30},"tetos":{"essenciais":"1300.00","lazer":"700.00"}}}"""
	}
}
