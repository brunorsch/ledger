package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.exception.RevogacaoSessaoIndisponivelException
import com.google.firebase.auth.FirebaseAuth

/**
 * Encerra as sessões do usuário no Firebase, revogando os refresh tokens de
 * todos os dispositivos. O ID token já emitido continua válido até expirar
 * (no máximo uma hora), porque a API não consulta revogação a cada requisição.
 *
 * O [firebaseAuth] é nulo quando a credencial do service account não está
 * configurada (ambiente local, testes); nesse caso a revogação fica indisponível.
 */
class SessaoService(private val firebaseAuth: FirebaseAuth?) {

	fun revogar(uid: String) {
		val auth = firebaseAuth ?: throw RevogacaoSessaoIndisponivelException()
		auth.revokeRefreshTokens(uid)
	}
}
