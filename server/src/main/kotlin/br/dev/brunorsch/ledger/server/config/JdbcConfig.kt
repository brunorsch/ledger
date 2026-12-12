package br.dev.brunorsch.ledger.server.config

import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import org.postgresql.util.PGobject
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration
import tools.jackson.databind.json.JsonMapper

/**
 * Conversões extras do Spring Data JDBC: `ParametrosCalculo` ↔ `PGobject`
 * (`jsonb`), serializando o JSON com o mesmo [JsonMapper] da aplicação
 * (Dinheiro como string).
 */
@Configuration
class JdbcConfig(objectMapper: JsonMapper) : AbstractJdbcConfiguration() {

	private val parametrosCalculoWritingConverter = ParametrosCalculoWritingConverter(objectMapper)
	private val parametrosCalculoReadingConverter = ParametrosCalculoReadingConverter(objectMapper)

	override fun userConverters(): List<*> = listOf(
		parametrosCalculoWritingConverter,
		parametrosCalculoReadingConverter,
	)

	@WritingConverter
	class ParametrosCalculoWritingConverter(
		private val objectMapper: JsonMapper,
	) : Converter<ParametrosCalculo, PGobject> {

		override fun convert(source: ParametrosCalculo): PGobject = PGobject().apply {
			type = "jsonb"
			value = objectMapper.writeValueAsString(source)
		}
	}

	@ReadingConverter
	class ParametrosCalculoReadingConverter(
		private val objectMapper: JsonMapper,
	) : Converter<PGobject, ParametrosCalculo> {

		override fun convert(source: PGobject): ParametrosCalculo =
			objectMapper.readValue(source.value, ParametrosCalculo::class.java)
	}
}
