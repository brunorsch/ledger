package br.dev.brunorsch.ledger.server.config

import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import javax.crypto.spec.SecretKeySpec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Named
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.get
import org.springframework.transaction.annotation.Transactional

@Transactional
class SegurancaApiTest : SuporteApiTest() {

	@ParameterizedTest(name = "token {0}")
	@MethodSource("tokensInvalidos")
	fun deveRetornar401QuandoTokenForInvalido(token: String) {
		mockMvc.get("/api/v1/meses/ultimo") { header(HttpHeaders.AUTHORIZATION, "Bearer $token") }
			.andExpect { status { isUnauthorized() } }
	}

	@Test
	fun deveCriarUsuarioComOProvedorDoTokenQuandoForOPrimeiroRequest() {
		mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao(UID_NOVO) }
			.andExpect { status { isOk() } }

		assertThat(provedorDoUsuario(UID_NOVO)).isEqualTo("google.com")
	}

	@Test
	fun deveManterOUsuarioEOProvedorQuandoLoginSeguinteVierDeOutroProvedor() {
		mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao(UID_NOVO) }
		val idPrimeiroLogin = TokenTestes.usuarioId(jdbcTemplate, UID_NOVO)

		mockMvc.get("/api/v1/gastos-fixos") {
			header(HttpHeaders.AUTHORIZATION, "Bearer ${TokenTestes.gerar(UID_NOVO, provedor = "facebook.com")}")
		}
			.andExpect { status { isOk() } }

		assertThat(TokenTestes.usuarioId(jdbcTemplate, UID_NOVO)).isEqualTo(idPrimeiroLogin)
		assertThat(provedorDoUsuario(UID_NOVO)).isEqualTo("google.com")
	}

	private fun provedorDoUsuario(uid: String): String =
		jdbcTemplate.queryForObject(
			"SELECT identity_provider FROM usuarios WHERE sujeito_provedor = ?",
			String::class.java,
			uid,
		)!!

	companion object {
		private const val UID_NOVO = "teste-seguranca-novo-uid"

		@JvmStatic
		fun tokensInvalidos(): List<Named<String>> = listOf(
			Named.of("expirado", TokenTestes.gerar("teste-expirado", expirado = true)),
			Named.of("de outra audiência", TokenTestes.gerar("teste-audiencia", audiencia = "outro-projeto")),
			Named.of(
				"assinado com outra chave",
				TokenTestes.gerar(
					"teste-assinatura",
					chave = SecretKeySpec("outro-segredo-diferente-com-32-bytes!!".toByteArray(), "HmacSHA256"),
				),
			),
		)
	}
}
