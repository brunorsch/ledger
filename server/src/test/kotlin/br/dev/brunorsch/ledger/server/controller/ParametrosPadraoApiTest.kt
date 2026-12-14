package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.put
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Transactional
class ParametrosPadraoApiTest : SuporteApiTest() {

	@Nested
	inner class Obter {

		@Test
		fun deveRetornarOsParametrosDoDocumentoQuandoUsuarioNaoTiverConfiguracao() {
			mockMvc.get("/api/v1/parametros-padrao") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.versaoEsquema") { value(1) } }
				.andExpect { jsonPath("$.percentuais.essenciais") { value(0.5) } }
				.andExpect { jsonPath("$.percentuais.lazer") { value(0.3) } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.tetos.lazer") { value("700.00") } }
		}

		@Test
		fun deveIgnorarAConfiguracaoDeOutroUsuario() {
			alterarParametrosPadrao(NOVOS_PARAMETROS, uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/parametros-padrao") { comAutorizacao() }
				.andExpect { jsonPath("$.percentuais.essenciais") { value(0.5) } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("1300.00") } }
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveGravarOsParametrosLidosDepoisPeloUsuario() {
			mockMvc.put("/api/v1/parametros-padrao") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = json(NOVOS_PARAMETROS)
			}
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("900.00") } }

			mockMvc.get("/api/v1/parametros-padrao") { comAutorizacao() }
				.andExpect { jsonPath("$.percentuais.essenciais") { value(0.4) } }
				.andExpect { jsonPath("$.percentuais.lazer") { value(0.2) } }
				.andExpect { jsonPath("$.tetos.essenciais") { value("900.00") } }
				.andExpect { jsonPath("$.tetos.lazer") { value("400.00") } }
		}

		@Test
		fun deveManterOsParametrosDosMesesJaCriados() {
			val mesId = criarMes()

			alterarParametrosPadrao(NOVOS_PARAMETROS)

			mockMvc.get("/api/v1/meses/$mesId") { comAutorizacao() }
				.andExpect { jsonPath("$.parametrosCalculo.percentuais.essenciais") { value(0.5) } }
				.andExpect { jsonPath("$.parametrosCalculo.percentuais.lazer") { value(0.3) } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.essenciais") { value("1300.00") } }
				.andExpect { jsonPath("$.parametrosCalculo.tetos.lazer") { value("700.00") } }
		}

		@Test
		fun deveNaoAlterarOsParametrosDeOutroUsuario() {
			alterarParametrosPadrao(NOVOS_PARAMETROS, uid = TokenTestes.UID_OUTRO)

			alterarParametrosPadrao(ParametrosCalculoFixture.parametrosCalculo(tetoEssenciais = Dinheiro("2000.00")))

			mockMvc.get("/api/v1/parametros-padrao") { comAutorizacao(TokenTestes.UID_OUTRO) }
				.andExpect { jsonPath("$.tetos.essenciais") { value("900.00") } }
		}
	}

	private companion object {
		val NOVOS_PARAMETROS = ParametrosCalculoFixture.parametrosCalculo(
			percentualEssenciais = BigDecimal("0.40"),
			percentualLazer = BigDecimal("0.20"),
			tetoEssenciais = Dinheiro("900.00"),
			tetoLazer = Dinheiro("400.00"),
		)
	}
}
