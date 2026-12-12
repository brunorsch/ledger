package br.dev.brunorsch.ledger.server.domain

import java.math.BigDecimal

/**
 * Distribuição das sobras de um mês (receitas − despesas) entre as categorias
 * essenciais, lazer e reservas, com tratamento de déficit.
 *
 * Use [DistribuicaoSobras.calcular] para obter a distribuição a partir do
 * restante do mês, do snapshot de parâmetros gravado no mês e das alternâncias
 * de investir e lazer.
 */
data class DistribuicaoSobras(
	val essenciais: Dinheiro,
	val lazer: Dinheiro,
	val reservas: Dinheiro,
	/** Exposto como `|restante|` quando `restante < 0`; `ZERO` caso contrário. */
	val deficit: Dinheiro,
) {
	companion object {
		private val PROPORCAO_LAZER_SEM_INVESTIR: BigDecimal = BigDecimal("0.30")
		private val DOIS: BigDecimal = BigDecimal(2)

		/**
		 * Calcula a distribuição das sobras do mês.
		 *
		 * Os percentuais e tetos vêm do [parametros], o snapshot gravado no
		 * mês na criação — nunca parâmetros globais atuais. Regra base
		 * (alternâncias padrão, ambas ligadas):
		 * - `essenciais = min(percentual de essenciais × restante, teto de essenciais)`
		 * - `lazer = min(percentual de lazer × restante, teto de lazer)`
		 * - `reservas = restante - essenciais - lazer`
		 *
		 * Alternâncias, aplicadas sobre a regra base:
		 * - `investir=false, lazer=true`: as reservas são redistribuídas, 30%
		 *   para lazer e 70% para essenciais. O lazer respeita o teto de lazer e
		 *   o excedente vai para essenciais, cujo teto é ignorado.
		 * - `investir=true, lazer=false`: o lazer é dividido ao meio entre
		 *   essenciais e reservas. Essenciais respeita o teto de essenciais e o
		 *   excedente vai para reservas.
		 * - `investir=false, lazer=false`: o restante vai inteiro para
		 *   essenciais, sem teto.
		 *
		 * As proporções 70/30 e 50/50 são fixas: não dependem dos percentuais do
		 * snapshot. Essenciais não tem alternância, por isso [calcular] só expõe
		 * `investir` e `lazer`.
		 *
		 * Quando `restante <= 0`, todas as categorias recebem zero e o déficit
		 * exposto é igual a `|restante|`. Modo de arredondamento: HALF_UP,
		 * consistente com [Dinheiro].
		 */
		fun calcular(
			restante: Dinheiro,
			parametros: ParametrosCalculo,
			investir: Boolean = true,
			lazer: Boolean = true,
		): DistribuicaoSobras {
			if (restante <= Dinheiro.ZERO) {
				return DistribuicaoSobras(
					essenciais = Dinheiro.ZERO,
					lazer = Dinheiro.ZERO,
					reservas = Dinheiro.ZERO,
					deficit = restante.abs(),
				)
			}

			val tetoEssenciais = parametros.tetos.essenciais
			val tetoLazer = parametros.tetos.lazer
			val essenciaisBase = restante.multiply(parametros.percentuais.essenciais).min(tetoEssenciais)
			val lazerBase = restante.multiply(parametros.percentuais.lazer).min(tetoLazer)
			val reservasBase = restante.subtract(essenciaisBase).subtract(lazerBase)

			return when {
				investir && lazer -> semDeficit(essenciaisBase, lazerBase, reservasBase)
				!investir && lazer -> {
					val lazerFinal = lazerBase.sum(reservasBase.multiply(PROPORCAO_LAZER_SEM_INVESTIR)).min(tetoLazer)
					semDeficit(restante.subtract(lazerFinal), lazerFinal, Dinheiro.ZERO)
				}
				investir && !lazer -> {
					val essenciaisFinal = essenciaisBase.sum(lazerBase.divide(DOIS, 2)).min(tetoEssenciais)
					semDeficit(essenciaisFinal, Dinheiro.ZERO, restante.subtract(essenciaisFinal))
				}
				else -> semDeficit(restante, Dinheiro.ZERO, Dinheiro.ZERO)
			}
		}

		private fun semDeficit(essenciais: Dinheiro, lazer: Dinheiro, reservas: Dinheiro) =
			DistribuicaoSobras(
				essenciais = essenciais,
				lazer = lazer,
				reservas = reservas,
				deficit = Dinheiro.ZERO,
			)
	}
}
