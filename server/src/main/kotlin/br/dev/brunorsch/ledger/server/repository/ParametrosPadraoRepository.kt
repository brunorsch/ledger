package br.dev.brunorsch.ledger.server.repository

import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import tools.jackson.databind.json.JsonMapper

/**
 * Parâmetros padrão de cada usuário (uma linha por usuário), gravados no mesmo
 * formato JSON do snapshot de parâmetros do mês.
 */
@Repository
class ParametrosPadraoRepository(
	private val jdbcTemplate: JdbcTemplate,
	private val jsonMapper: JsonMapper,
) {

	fun buscar(usuarioId: Long): ParametrosCalculo? =
		jdbcTemplate.query(
			"SELECT parametros_calculo FROM parametros_padrao WHERE usuario_id = ?",
			{ rs, _ -> jsonMapper.readValue(rs.getString("parametros_calculo"), ParametrosCalculo::class.java) },
			usuarioId,
		).firstOrNull()

	fun salvar(usuarioId: Long, parametros: ParametrosCalculo) {
		jdbcTemplate.update(
			"""
			INSERT INTO parametros_padrao (usuario_id, parametros_calculo)
			VALUES (?, ?::jsonb)
			ON CONFLICT (usuario_id)
			DO UPDATE SET parametros_calculo = EXCLUDED.parametros_calculo, atualizado_em = now()
			""".trimIndent(),
			usuarioId,
			jsonMapper.writeValueAsString(parametros),
		)
	}
}
