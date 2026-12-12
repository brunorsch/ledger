package br.dev.brunorsch.ledger.server.domain

import java.math.BigDecimal

/**
 * Parâmetros de cálculo gravados em cada mês na criação.
 *
 * O passado não muda: alterar um parâmetro vale apenas para os meses criados
 * depois da alteração — cada mês usa a cópia gravada nele. O [versaoEsquema]
 * identifica o formato da estrutura e permite evoluí-la sem quebrar snapshots
 * antigas (que vivem para sempre enquanto o código muda).
 */
data class ParametrosCalculo(
	val versaoEsquema: Int,
	val percentuais: Percentuais,
	val tetos: Tetos,
) {

	/**
	 * Rejeita percentuais fora de 0 a 1 (0% a 100%) e essenciais e lazer
	 * somando mais de 1. Tetos negativos já são barrados pelo [Dinheiro].
	 */
	fun validar() {
		validarPercentual("essenciais", percentuais.essenciais)
		validarPercentual("lazer", percentuais.lazer)
		require(percentuais.essenciais.add(percentuais.lazer) <= BigDecimal.ONE) {
			"A soma de percentuais.essenciais e percentuais.lazer não pode passar de 1 (100%)"
		}
	}

	private fun validarPercentual(campo: String, valor: BigDecimal) {
		require(valor >= BigDecimal.ZERO && valor <= BigDecimal.ONE) {
			"percentuais.$campo deve estar entre 0 e 1 (0% e 100%): ${valor.toPlainString()}"
		}
	}

	data class Percentuais(
		val essenciais: BigDecimal,
		val lazer: BigDecimal,
	)

	data class Tetos(
		val essenciais: Dinheiro,
		val lazer: Dinheiro,
	)
}
