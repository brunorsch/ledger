package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.dto.AlterarGastoFixoRequest
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

@Transactional
class GastoFixoApiTest : SuporteApiTest() {

	@Nested
	inner class Criar {

		@Test
		fun deveCriarGastoFixoAtivo() {
			mockMvc.post("/api/v1/gastos-fixos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(GastoFixoFixture.criarRequest(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00")))
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.id") { isNotEmpty() } }
				.andExpect { jsonPath("$.descricao") { value("Aluguel") } }
				.andExpect { jsonPath("$.valorPadrao") { value("1500.00") } }
				.andExpect { jsonPath("$.ativo") { value(true) } }
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveListarSoOsGastosFixosAtivos() {
			criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel"))
			val desativado = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Academia"))
			mockMvc.delete("/api/v1/gastos-fixos/$desativado") { comAutorizacao() }

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.length()") { value(1) } }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
		}

		@Test
		fun deveNaoListarGastosFixosDeOutroUsuario() {
			criarGastoFixo(uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.length()") { value(0) } }
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveAlterarSoOsCamposInformados() {
			val gastoFixoId = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00")))

			mockMvc.patch("/api/v1/gastos-fixos/$gastoFixoId") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarGastoFixoRequest(descricao = "Aluguel novo"))
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.descricao") { value("Aluguel novo") } }
				.andExpect { jsonPath("$.valorPadrao") { value("1500.00") } }
				.andExpect { jsonPath("$.ativo") { value(true) } }
		}

		@Test
		fun deveRetornar404SemAlterarQuandoGastoFixoForDeOutroUsuario() {
			val gastoFixoId = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel"), uid = TokenTestes.UID_OUTRO)

			mockMvc.patch("/api/v1/gastos-fixos/$gastoFixoId") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(AlterarGastoFixoRequest(descricao = "Tentativa"))
			}
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveDesativarOGastoFixo() {
			val gastoFixoId = criarGastoFixo()

			mockMvc.delete("/api/v1/gastos-fixos/$gastoFixoId") { comAutorizacao() }
				.andExpect { status { isNoContent() } }

			val ativo = jdbcTemplate.queryForObject(
				"SELECT ativo FROM gastos_fixos WHERE id_publico = ?::uuid",
				Boolean::class.java,
				gastoFixoId,
			)
			assertThat(ativo).isFalse()
		}

		@Test
		fun deveRetornar404SemDesativarQuandoGastoFixoForDeOutroUsuario() {
			val gastoFixoId = criarGastoFixo(uid = TokenTestes.UID_OUTRO)

			mockMvc.delete("/api/v1/gastos-fixos/$gastoFixoId") { comAutorizacao() }
				.andExpect { status { isNotFound() } }

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.length()") { value(1) } }
		}
	}
}
