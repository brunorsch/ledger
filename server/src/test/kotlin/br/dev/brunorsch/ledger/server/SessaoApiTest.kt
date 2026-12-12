package br.dev.brunorsch.ledger.server

import br.dev.brunorsch.ledger.server.service.SessaoService
import br.dev.brunorsch.ledger.server.suporte.SuportePostgres
import br.dev.brunorsch.ledger.server.suporte.TokenTestes
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import com.google.firebase.auth.FirebaseAuth
import io.mockk.clearMocks
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

@SpringBootTest
@AutoConfigureMockMvc
@Import(SessaoApiTest.FirebaseFalso::class)
class SessaoApiTest : SuportePostgres() {

	@Autowired
	lateinit var mockMvc: MockMvc

	@BeforeEach
	fun limparChamadas() {
		clearMocks(firebaseAuth)
	}

	@Test
	fun deveRevogarAsSessoesDoUsuarioDoTokenERetornar204QuandoAutenticado() {
		mockMvc.post("/api/v1/logout") { comAutorizacao() }
			.andExpect { status { isNoContent() } }

		verify(exactly = 1) { firebaseAuth.revokeRefreshTokens(TokenTestes.UID_PADRAO) }
	}

	@Test
	fun deveRetornar401SemRevogarQuandoNaoHouverToken() {
		mockMvc.post("/api/v1/logout")
			.andExpect { status { isUnauthorized() } }

		verify(exactly = 0) { firebaseAuth.revokeRefreshTokens(any()) }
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
