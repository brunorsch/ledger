package br.dev.brunorsch.ledger.server.suporte

import br.dev.brunorsch.ledger.server.domain.Mes
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.repository.MesRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.jdbc.core.JdbcTemplate
import java.time.LocalDate
import java.util.UUID

/**
 * Base dos testes de repositório: camada de dados sobre o PostgreSQL do
 * [SuportePostgres], sem a camada web. Cada teste roda numa transação desfeita
 * no fim. O Jackson é necessário porque o `JdbcConfig` grava os parâmetros de
 * cálculo em JSONB.
 */
@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(JacksonAutoConfiguration::class)
abstract class SuporteRepositorioTest : SuportePostgres() {

	@Autowired
	lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	lateinit var mesRepository: MesRepository

	fun inserirUsuario(uid: String): Long =
		jdbcTemplate.queryForObject(
			"INSERT INTO usuarios (sujeito_provedor, identity_provider) VALUES (?, 'google.com') RETURNING id",
			Long::class.java,
			uid,
		)!!

	fun inserirMes(
		usuarioId: Long,
		idPublico: UUID = MesFixture.ID_PUBLICO,
		mesReferencia: LocalDate = MesFixture.MES_REFERENCIA,
	): Mes = mesRepository.save(
		MesFixture.mes(id = null, idPublico = idPublico, usuarioId = usuarioId, mesReferencia = mesReferencia),
	)
}
