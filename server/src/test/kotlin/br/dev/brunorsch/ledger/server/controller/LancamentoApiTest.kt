package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.dto.AlterarLancamentoRequest
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

@Transactional
class LancamentoApiTest : SuporteApiTest() {

	@Nested
	inner class Criar {

		@Test
		fun deveCriarDespesaNaoPagaNoMes() {
			val mesId = criarMes()

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(LancamentoFixture.criarDespesaRequest(descricao = "Mercado", valor = Dinheiro("250.50")))
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.id") { isNotEmpty() } }
				.andExpect { jsonPath("$.tipo") { value("DESPESA") } }
				.andExpect { jsonPath("$.descricao") { value("Mercado") } }
				.andExpect { jsonPath("$.valor") { value("250.50") } }
				.andExpect { jsonPath("$.pago") { value(false) } }
				.andExpect { jsonPath("$.origemGastoFixo") { value(false) } }
		}

		@Test
		fun deveRetornar404SemCriarQuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)

			mockMvc.post("/api/v1/meses/$mesId/lancamentos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(LancamentoFixture.criarDespesaRequest())
			}
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.length()") { value(0) } }
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveListarSoOsLancamentosDoMes() {
			val outubro = criarMes()
			val novembro = criarMes(MesFixture.criarRequest(mesReferencia = NOVEMBRO))
			criarLancamento(outubro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1000.00")))
			criarLancamento(outubro, LancamentoFixture.criarDespesaRequest(valor = Dinheiro("100.00")))
			criarLancamento(novembro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("2000.00")))

			mockMvc.get("/api/v1/meses/$outubro/lancamentos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.length()") { value(2) } }
				.andExpect { jsonPath("$[0].valor") { value("1000.00") } }
				.andExpect { jsonPath("$[1].valor") { value("100.00") } }
		}

		@Test
		fun deveRetornar404QuandoMesForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)
			criarLancamento(mesId, uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveMarcarDespesaComoPagaPreenchendoAData() {
			val lancamentoId = criarLancamento(criarMes())

			mockMvc.patch("/api/v1/lancamentos/$lancamentoId") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarLancamentoRequest(pago = true))
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.pago") { value(true) } }
				.andExpect { jsonPath("$.pagoEm") { isNotEmpty() } }
		}

		@Test
		fun deveMudarOSumarioDoProprioMesSemAlterarOutroMesQuandoValorForEditado() {
			val outubro = criarMes()
			val novembro = criarMes(MesFixture.criarRequest(mesReferencia = NOVEMBRO))
			val receitaOutubro = criarLancamento(outubro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1000.00")))
			criarLancamento(novembro, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("1000.00")))

			mockMvc.patch("/api/v1/lancamentos/$receitaOutubro") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarLancamentoRequest(valor = Dinheiro("1500.00")))
			}

			mockMvc.get("/api/v1/meses/$outubro/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.receitas") { value("1500.00") } }
			mockMvc.get("/api/v1/meses/$novembro/sumario") { comAutorizacao() }
				.andExpect { jsonPath("$.receitas") { value("1000.00") } }
		}

		@Test
		fun deveRetornar404SemAlterarQuandoLancamentoForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)
			val lancamentoId = criarLancamento(mesId, uid = TokenTestes.UID_OUTRO)

			mockMvc.patch("/api/v1/lancamentos/$lancamentoId") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarLancamentoRequest(pago = true))
			}
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$[0].pago") { value(false) } }
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveRemoverOLancamentoDoMes() {
			val mesId = criarMes()
			val lancamentoId = criarLancamento(mesId)

			mockMvc.delete("/api/v1/lancamentos/$lancamentoId") { comAutorizacao() }
				.andExpect { status { isNoContent() } }

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao() }
				.andExpect { jsonPath("$.length()") { value(0) } }
		}

		@Test
		fun deveRetornar404SemRemoverQuandoLancamentoForDeOutroUsuario() {
			val mesId = criarMes(uid = TokenTestes.UID_OUTRO)
			val lancamentoId = criarLancamento(mesId, uid = TokenTestes.UID_OUTRO)

			mockMvc.delete("/api/v1/lancamentos/$lancamentoId") { comAutorizacao() }
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/meses/$mesId/lancamentos") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.length()") { value(1) } }
		}
	}

	companion object {
		private val NOVEMBRO: LocalDate = LocalDate.of(2026, 11, 1)
	}
}
