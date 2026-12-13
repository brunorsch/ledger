package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.dto.AlterarAlternanciasRequest
import br.dev.brunorsch.ledger.server.dto.AlterarGastoFixoRequest
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional

@Transactional
class MesApiTest : SuporteApiTest() {

	@Nested
	inner class Criar {

		@Test
		fun deveCriarMesComOsParametrosEAsAlternancias() {
			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(MesFixture.criarRequest(alternarInvestir = false))
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.id") { isNotEmpty() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
				.andExpect { jsonPath("$.parametrosCalculo.versaoEsquema") { value(1) } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.alternarInvestir") { value(false) } }
				.andExpect { jsonPath("$.alternarLazer") { value(true) } }
				.andExpect { jsonPath("$.criadoEm") { isNotEmpty() } }
		}

		@Test
		fun deveCriarMesQuandoOutroUsuarioJaTiverAMesmaReferencia() {
			criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.post("/api/v1/meses") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(MesFixture.criarRequest())
			}
				.andExpect { status { isCreated() } }
		}

		@Test
		fun deveGerarDespesaNaoPagaSoParaOsGastosFixosAtivosDoUsuario() {
			criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00")))
			val desativado = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Academia"))
			mockMvc.delete("/api/v1/gastos-fixos/$desativado") { comAutorizacao() }
			criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Internet"), uid = TokenTestes.UID_OUTRO)

			val mesId = criarMes()

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.length()") { value(1) } }
				.andExpect { jsonPath("$[0].tipo") { value("DESPESA") } }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
				.andExpect { jsonPath("$[0].valor") { value("1500.00") } }
				.andExpect { jsonPath("$[0].pago") { value(false) } }
				.andExpect { jsonPath("$[0].origemGastoFixo") { value(true) } }
		}

		@Test
		fun deveManterADespesaGeradaQuandoGastoFixoForAlteradoDepois() {
			val gastoFixoId = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00")))
			val mesId = criarMes()

			mockMvc.patch("/api/v1/gastos-fixos/$gastoFixoId") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarGastoFixoRequest(descricao = "Aluguel novo", valorPadrao = Dinheiro("1800.00")))
			}

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { jsonPath("$.length()") { value(1) } }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
				.andExpect { jsonPath("$[0].valor") { value("1500.00") } }
		}

		@Test
		fun deveNaoGerarDespesaQuandoGastoFixoForCriadoDepoisDoMes() {
			val mesId = criarMes()

			criarGastoFixo()

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { jsonPath("$.length()") { value(0) } }
		}
	}

	@Nested
	inner class ObterPorId {

		@Test
		fun deveRetornarOMesDoUsuario() {
			val mesId = criarMes()

			mockMvc.get("/api/v1/meses/$mesId") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.id") { value(mesId) } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
		}

		@Test
		fun deveRetornar404QuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/meses/$mesId") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
		}
	}

	@Nested
	inner class ObterUltimo {

		@Test
		fun deveRetornarOMesMaisRecenteDoUsuario() {
			criarMes(MesFixture.criarRequest(mesReferencia = OUTUBRO))
			criarMes(MesFixture.criarRequest(mesReferencia = NOVEMBRO))

			mockMvc.get("/api/v1/meses/ultimo") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-11-01") } }
		}

		@Test
		fun deveIgnorarMesMaisRecenteQuandoForDeOutroUsuario() {
			criarMes(MesFixture.criarRequest(mesReferencia = OUTUBRO))
			criarMes(MesFixture.criarRequest(mesReferencia = NOVEMBRO), uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/meses/ultimo") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
		}
	}

	@Nested
	inner class ObterPorReferencia {

		@Test
		fun deveRetornarOMesDaReferencia() {
			criarMes()

			mockMvc.get("/api/v1/meses") {
				comAutorizacao()
				param("referencia", "2026-10")
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.mesReferencia") { value("2026-10-01") } }
		}

		@Test
		fun deveRetornar404QuandoSoOutroUsuarioTiverAReferencia() {
			criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/meses") {
				comAutorizacao()
				param("referencia", "2026-10")
			}
				.andExpect { status { isNotFound() } }
		}
	}

	@Nested
	inner class ObterSumario {

		@Test
		fun deveCalcularSumarioEDistribuicaoComOsLancamentosDoMes() {
			val mesId = criarMes()
			criarLancamento(mesId, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("2000.00")))
			criarLancamento(mesId, LancamentoFixture.criarDespesaRequest(valor = Dinheiro("500.00"), pago = true))
			criarLancamento(mesId, LancamentoFixture.criarDespesaRequest(valor = Dinheiro("306.92")))

			mockMvc.get("/api/v1/meses/$mesId/sumario") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.receitas") { value("2000.00") } }
				.andExpect { jsonPath("$.despesas") { value("806.92") } }
				.andExpect { jsonPath("$.aPagar") { value("306.92") } }
				.andExpect { jsonPath("$.restante") { value("1193.08") } }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("596.54") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("357.92") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("238.62") } }
				.andExpect { jsonPath("$.distribuicao.deficit") { value("0.00") } }
		}

		@Test
		fun deveUsarOSnapshotDeParametrosDeCadaMesQuandoMesesTiveremParametrosDiferentes() {
			val outubro = criarMes(MesFixture.criarRequest(mesReferencia = OUTUBRO))
			val novembro = criarMes(
				MesFixture.criarRequest(
					mesReferencia = NOVEMBRO,
					parametrosCalculo = ParametrosCalculoFixture.parametrosCalculo(
						percentualEssenciais = BigDecimal("0.40"),
						percentualLazer = BigDecimal("0.20"),
						tetoEssenciais = Dinheiro("900.00"),
						tetoLazer = Dinheiro("400.00"),
					),
				),
			)
			criarLancamento(outubro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1193.08")))
			criarLancamento(novembro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1193.08")))

			mockMvc.get("/api/v1/meses/$outubro/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("596.54") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("357.92") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("238.62") } }
			mockMvc.get("/api/v1/meses/$novembro/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("477.23") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("238.62") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("477.23") } }
		}

		@Test
		fun deveRetornar404QuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/meses/$mesId/sumario") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
		}
	}

	@Nested
	inner class AlterarAlternancias {

		@Test
		fun deveRedistribuirAsSobrasQuandoInvestirForDesligado() {
			val mesId = criarMes()
			criarLancamento(mesId, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1193.08")))

			mockMvc.patch("/api/v1/meses/$mesId/alternancias") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarAlternanciasRequest(alternarInvestir = false))
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.alternarInvestir") { value(false) } }
				.andExpect { jsonPath("$.alternarLazer") { value(true) } }

			mockMvc.get("/api/v1/meses/$mesId/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("763.57") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("429.51") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("0.00") } }
		}

		@Test
		fun deveRetornar404SemAlterarQuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.patch("/api/v1/meses/$mesId/alternancias") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarAlternanciasRequest(alternarInvestir = false))
			}
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/meses/$mesId") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.alternarInvestir") { value(true) } }
		}
	}

	@Nested
	inner class AlterarParametrosCalculo {

		@Test
		fun deveDistribuirAsSobrasComOsNovosParametros() {
			val mesId = criarMes()
			criarLancamento(mesId, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1193.08")))

			mockMvc.put("/api/v1/meses/$mesId/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(NOVOS_PARAMETROS)
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("900.00") } }

			mockMvc.get("/api/v1/meses/$mesId/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("477.23") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("238.62") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("477.23") } }
		}

		@Test
		fun deveManterParametrosEDistribuicaoDosOutrosMeses() {
			val outubro = criarMes(MesFixture.criarRequest(mesReferencia = OUTUBRO))
			val novembro = criarMes(MesFixture.criarRequest(mesReferencia = NOVEMBRO))
			criarLancamento(novembro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1193.08")))

			mockMvc.put("/api/v1/meses/$outubro/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(NOVOS_PARAMETROS)
			}

			mockMvc.get("/api/v1/meses/$novembro") { comAutorizacao() }
				.andExpect { jsonPath("$.parametrosCalculo.percentuais.essenciais") { value(0.5) } }
				.andExpect { jsonPath("$.parametrosCalculo.percentuais.lazer") { value(0.3) } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.lazer") { value("700.00") } }
			mockMvc.get("/api/v1/meses/$novembro/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.distribuicao.essenciais") { value("596.54") } }
				.andExpect { jsonPath("$.distribuicao.lazer") { value("357.92") } }
				.andExpect { jsonPath("$.distribuicao.reservas") { value("238.62") } }
		}

		@Test
		fun deveRetornar404SemAlterarQuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.put("/api/v1/meses/$mesId/parametros-calculo") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(NOVOS_PARAMETROS)
			}
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/meses/$mesId") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("1300.00") } }
		}
	}

	companion object {
		private val OUTUBRO: LocalDate = MesFixture.MES_REFERENCIA
		private val NOVEMBRO: LocalDate = LocalDate.of(2026, 11, 1)
		private val NOVOS_PARAMETROS = ParametrosCalculoFixture.parametrosCalculo(
			percentualEssenciais = BigDecimal("0.40"),
			percentualLazer = BigDecimal("0.20"),
			tetoEssenciais = Dinheiro("900.00"),
			tetoLazer = Dinheiro("400.00"),
		)
	}
}
