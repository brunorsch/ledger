package br.dev.brunorsch.ledger.server.config

import br.dev.brunorsch.ledger.server.service.SessaoService
import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Inicializa o Firebase Admin SDK a partir do arquivo do service account
 * apontado por `GOOGLE_APPLICATION_CREDENTIALS`. Sem a variável, a aplicação
 * sobe normalmente e o logout responde 503.
 */
@Configuration
class FirebaseConfig {

	private val log = LoggerFactory.getLogger(FirebaseConfig::class.java)

	@Bean
	fun sessaoService(@Value("\${GOOGLE_APPLICATION_CREDENTIALS:}") credenciais: String): SessaoService {
		if (credenciais.isBlank()) {
			log.warn("GOOGLE_APPLICATION_CREDENTIALS não configurada: o logout não vai revogar as sessões no Firebase")
			return SessaoService(firebaseAuth = null)
		}

		val opcoes = FirebaseOptions.builder()
			.setCredentials(GoogleCredentials.getApplicationDefault())
			.build()
		return SessaoService(FirebaseAuth.getInstance(FirebaseApp.initializeApp(opcoes)))
	}
}
