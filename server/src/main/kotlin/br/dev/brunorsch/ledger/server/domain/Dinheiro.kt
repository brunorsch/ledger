package br.dev.brunorsch.ledger.server.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Valor monetário do Ledger.
 *
 * Regras do tipo:
 * - Sempre não negativo. O construtor padrão rejeita valores negativos com
 *   [IllegalArgumentException]. Para representar valores com sinal (ex.: déficit
 *   do mês), use [allowNegative].
 * - Sempre com escala 2. A escala é normalizada na criação com
 *   [RoundingMode.HALF_UP], o único modo de arredondamento do domínio:
 *   `Dinheiro("10")` é `10.00` e `Dinheiro("0.125")` é `0.13`. Assim, valores
 *   iguais também são iguais no `equals`, que no [BigDecimal] considera a escala.
 */
@JvmInline
value class Dinheiro private constructor(val valor: BigDecimal) : Comparable<Dinheiro> {

	override fun compareTo(outro: Dinheiro): Int = valor.compareTo(outro.valor)

	/** Soma e normaliza o resultado com HALF_UP. */
	fun sum(outro: Dinheiro): Dinheiro = Dinheiro.criar(valor.add(outro.valor))

	/**
	 * Subtrai e normaliza o resultado com HALF_UP. Lança [IllegalArgumentException]
	 * se o resultado for negativo; use [allowNegative] para representar déficit.
	 */
	fun subtract(outro: Dinheiro): Dinheiro = Dinheiro.criar(valor.subtract(outro.valor))

	/**
	 * Subtrai admitindo resultado negativo (ex.: déficit do mês). Normaliza o
	 * resultado com HALF_UP. Use [subtract] quando quiser preservar a invariante
	 * não-negativa do tipo.
	 */
	fun subtractAllowingNegative(outro: Dinheiro): Dinheiro =
		Dinheiro.allowNegative(valor.subtract(outro.valor))

	/** Multiplica por um fator e normaliza o resultado com HALF_UP. */
	fun multiply(fator: BigDecimal): Dinheiro = Dinheiro.criar(valor.multiply(fator))

	/** Divide por um divisor com a [escala] informada e HALF_UP, normalizando o resultado. */
	fun divide(divisor: BigDecimal, escala: Int): Dinheiro =
		Dinheiro.criar(valor.divide(divisor, escala, RoundingMode.HALF_UP))

	/** Menor entre este e [outro] (não os modifica). */
	fun min(outro: Dinheiro): Dinheiro = if (compareTo(outro) <= 0) this else outro

	/** Valor absoluto como [Dinheiro] não-negativo. */
	fun abs(): Dinheiro = if (compareTo(Dinheiro.ZERO) < 0) Dinheiro(valor.negate()) else this

	companion object {

		/** Zero, singleton. */
		val ZERO: Dinheiro = Dinheiro(normalizar(BigDecimal.ZERO))

		/** Cria a partir de uma string (ex.: `"1193.08"`), normalizando e validando. */
		operator fun invoke(valor: String): Dinheiro = criar(BigDecimal(valor))

		/** Cria a partir de um [BigDecimal], normalizando e validando. */
		operator fun invoke(valor: BigDecimal): Dinheiro = criar(valor)

		/** Cria a partir de uma string permitindo sinal negativo (ex.: déficit). */
		fun allowNegative(valor: String): Dinheiro = Dinheiro(normalizar(BigDecimal(valor)))

		/** Cria a partir de um [BigDecimal] permitindo sinal negativo (ex.: déficit). */
		fun allowNegative(valor: BigDecimal): Dinheiro = Dinheiro(normalizar(valor))

		private fun criar(valor: BigDecimal): Dinheiro {
			val normalizado = normalizar(valor)
			require(normalizado.signum() >= 0) {
				"Dinheiro não pode ser negativo: $normalizado. Use Dinheiro.allowNegative para valores negativos (ex.: déficit)."
			}
			return Dinheiro(normalizado)
		}

		private fun normalizar(valor: BigDecimal): BigDecimal = valor.setScale(2, RoundingMode.HALF_UP)
	}
}
