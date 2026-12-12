package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.exception.RevogacaoSessaoIndisponivelException
import com.google.firebase.auth.FirebaseAuth
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import kotlin.test.Test

class SessaoServiceTest {

	@Nested
	inner class Revogar {

		@Test
		fun deveRevogarOsRefreshTokensDoUsuarioQuandoFirebaseEstiverConfigurado() {
			val firebaseAuth = mockk<FirebaseAuth>(relaxed = true)

			SessaoService(firebaseAuth).revogar("uid-1")

			verify(exactly = 1) { firebaseAuth.revokeRefreshTokens("uid-1") }
		}

		@Test
		fun deveLancarIndisponivelQuandoFirebaseNaoEstiverConfigurado() {
			assertThatThrownBy { SessaoService(firebaseAuth = null).revogar("uid-1") }
				.isInstanceOf(RevogacaoSessaoIndisponivelException::class.java)
		}
	}
}
