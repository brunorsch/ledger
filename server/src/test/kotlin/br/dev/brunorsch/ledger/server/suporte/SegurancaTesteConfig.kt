package br.dev.brunorsch.ledger.server.suporte

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtAudienceValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtIssuerValidator
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

/**
 * Substitui o decoder de produção por um de chave simétrica (`HS256`), para que
 * os testes assinem tokens localmente sem depender do Firebase.
 */
@TestConfiguration
class SegurancaTesteConfig {

	@Bean
	@Primary
	fun jwtDecoder(): JwtDecoder {
		val decoder = NimbusJwtDecoder.withSecretKey(CHAVE)
			.macAlgorithm(MacAlgorithm.HS256)
			.build()
		decoder.setJwtValidator(
			JwtValidators.createDefaultWithValidators(
				JwtIssuerValidator(ISSUER),
				JwtAudienceValidator(AUDIENCE),
			),
		)
		return decoder
	}

	companion object {
		const val ISSUER = "https://securetoken.google.com/teste-projeto"
		const val AUDIENCE = "teste-projeto"

		private const val SEGREDO = "segredo-de-teste-token-fake-com-32-bytes!!"

		val CHAVE: SecretKey = SecretKeySpec(SEGREDO.toByteArray(), "HmacSHA256")
	}
}
