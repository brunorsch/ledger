package br.dev.brunorsch.ledger.server.domain

import java.math.BigDecimal

/**
 * Parâmetros de cálculo gravados em cada mês na criação.
 *
 * Cada mês usa a cópia gravada nele: editar os parâmetros de um mês não altera
 * nenhum outro mês. O [versaoEsquema] identifica o formato da estrutura e
 * permite evoluí-la sem quebrar snapshots antigas (que vivem para sempre
 * enquanto o código muda).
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

	companion object {

		/** Parâmetros do documento original, usados enquanto o usuário não configura os seus. */
		val PADRAO = ParametrosCalculo(
			versaoEsquema = 1,
			percentuais = Percentuais(essenciais = BigDecimal("0.50"), lazer = BigDecimal("0.30")),
			tetos = Tetos(essenciais = Dinheiro("1300.00"), lazer = Dinheiro("700.00")),
		)
	}
}
