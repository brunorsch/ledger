package br.dev.brunorsch.ledger.server.suporte

import com.nimbusds.jose.JOSEObjectType
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import org.springframework.jdbc.core.JdbcTemplate
import java.time.Instant
import java.util.Date
import javax.crypto.SecretKey

/** Gera tokens compatíveis com [SegurancaTesteConfig] e apoia a asserção de usuários. */
object TokenTestes {

	const val UID_PADRAO = "teste-usuario-1"
	const val UID_OUTRO = "teste-usuario-2"

	fun autorizacao(uid: String = UID_PADRAO): String = "Bearer ${gerar(uid)}"

	fun gerar(
		uid: String,
		provedor: String = "google.com",
		expirado: Boolean = false,
		audiencia: String = SegurancaTesteConfig.AUDIENCE,
		issuer: String = SegurancaTesteConfig.ISSUER,
		chave: SecretKey = SegurancaTesteConfig.CHAVE,
	): String {
		val agora = Instant.now()
		val expiracao = if (expirado) agora.minusSeconds(3600) else agora.plusSeconds(3600)
		val reivindicacoes = JWTClaimsSet.Builder()
			.issuer(issuer)
			.audience(audiencia)
			.subject(uid)
			.issueTime(Date.from(expiracao.minusSeconds(3600)))
			.expirationTime(Date.from(expiracao))
			.claim("firebase", mapOf("sign_in_provider" to provedor))
			.build()
		val header = JWSHeader.Builder(JWSAlgorithm.HS256).type(JOSEObjectType.JWT).build()

		val token = SignedJWT(header, reivindicacoes)
		token.sign(MACSigner(chave))
		return token.serialize()
	}

	fun usuarioId(jdbcTemplate: JdbcTemplate, uid: String): Long =
		jdbcTemplate.queryForObject(
			"SELECT id FROM usuarios WHERE sujeito_provedor = ?",
			Long::class.java,
			uid,
		)!!
}
