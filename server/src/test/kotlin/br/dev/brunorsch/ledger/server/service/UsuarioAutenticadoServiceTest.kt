package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.config.CorrelationIdFilter
import br.dev.brunorsch.ledger.server.exception.UsuarioNaoEncontradoException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.slf4j.MDC
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken

class UsuarioAutenticadoServiceTest {

	private val jdbcTemplate = mockk<JdbcTemplate>()
	private val usuarioAutenticadoService = UsuarioAutenticadoService(jdbcTemplate)

	@AfterEach
	fun limparMdc() {
		MDC.clear()
	}

	@Nested
	inner class Resolver {

		@Test
		fun deveRetornarIdExistenteQuandoUsuarioJaTiverFeitoLogin() {
			every { jdbcTemplate.update(any<String>(), UID, "google.com") } returns 0
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, UID) } returns 7L

			val usuarioId = usuarioAutenticadoService.resolver(autenticacaoJwt(provedor = "google.com"))

			assertThat(usuarioId).isEqualTo(7L)
		}

		@Test
		fun deveCriarUsuarioComOProvedorDoTokenQuandoForOPrimeiroLogin() {
			every { jdbcTemplate.update(any<String>(), UID, "facebook.com") } returns 1
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, UID) } returns 8L

			usuarioAutenticadoService.resolver(autenticacaoJwt(provedor = "facebook.com"))

			verify(exactly = 1) { jdbcTemplate.update(match<String> { it.startsWith("INSERT INTO usuarios") }, UID, "facebook.com") }
		}

		@Test
		fun devePublicarOIdDoUsuarioNoMdc() {
			every { jdbcTemplate.update(any<String>(), UID, "google.com") } returns 0
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, UID) } returns 7L

			usuarioAutenticadoService.resolver(autenticacaoJwt(provedor = "google.com"))

			assertThat(MDC.get(CorrelationIdFilter.CHAVE_USUARIO_ID)).isEqualTo("7")
		}

		@Test
		fun deveRetornarOIdDoPrincipalSemConsultarOBancoQuandoAutenticacaoForLocal() {
			val autenticacao = UsernamePasswordAuthenticationToken(UsuarioAutenticadoLocal(5L), null, emptyList())

			val usuarioId = usuarioAutenticadoService.resolver(autenticacao)

			assertThat(usuarioId).isEqualTo(5L)
			verify(exactly = 0) { jdbcTemplate.update(any<String>(), *anyVararg()) }
		}

		@Test
		fun deveLancarUsuarioNaoEncontradoQuandoPrincipalForDesconhecido() {
			val autenticacao = UsernamePasswordAuthenticationToken("anonimo", null, emptyList())

			assertThatThrownBy { usuarioAutenticadoService.resolver(autenticacao) }
				.isInstanceOf(UsuarioNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class ResolverLocal {

		@Test
		fun deveRetornarOIdDoHeaderQuandoUsuarioExistir() {
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, 5L) } returns 1L

			val usuarioId = usuarioAutenticadoService.resolverLocal(5L)

			assertThat(usuarioId).isEqualTo(5L)
		}

		@Test
		fun deveUsarOUsuarioSementeQuandoHeaderEstiverAusente() {
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, 1L) } returns 1L

			val usuarioId = usuarioAutenticadoService.resolverLocal(null)

			assertThat(usuarioId).isEqualTo(1L)
		}

		@Test
		fun deveLancarUsuarioNaoEncontradoQuandoUsuarioDoHeaderNaoExistir() {
			every { jdbcTemplate.queryForObject(any<String>(), Long::class.java, 99L) } returns 0L

			assertThatThrownBy { usuarioAutenticadoService.resolverLocal(99L) }
				.isInstanceOf(UsuarioNaoEncontradoException::class.java)
		}
	}

	private fun autenticacaoJwt(provedor: String): JwtAuthenticationToken {
		val jwt = Jwt.withTokenValue("token")
			.header("alg", "none")
			.subject(UID)
			.claim("firebase", mapOf("sign_in_provider" to provedor))
			.build()
		return JwtAuthenticationToken(jwt)
	}

	private companion object {
		const val UID = "uid-firebase-1"
	}
}
