package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.service.SessaoService
import br.dev.brunorsch.ledger.server.suporte.SuporteApiTest
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.google.firebase.auth.FirebaseAuth
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.test.web.servlet.post

@Import(SessaoApiTest.FirebaseFalso::class)
class SessaoApiTest : SuporteApiTest() {

	@Nested
	inner class Sair {

		@Test
		fun deveRevogarAsSessoesDoUsuarioDoTokenERetornar204() {
			mockMvc.post("/api/v1/logout") { comAutorizacao() }
				.andExpect { status { isNoContent() } }

			verify(exactly = 1) { firebaseAuth.revokeRefreshTokens(TokenTestes.UID_PADRAO) }
		}
	}

	@TestConfiguration
	class FirebaseFalso {

		@Bean
		@Primary
		fun sessaoServiceComFirebaseFalso(): SessaoService = SessaoService(firebaseAuth)
	}

	companion object {
		private val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)
	}
}
