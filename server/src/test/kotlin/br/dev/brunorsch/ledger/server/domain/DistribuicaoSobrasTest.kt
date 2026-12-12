package br.dev.brunorsch.ledger.server.domain

import org.assertj.core.api.Assertions.assertThat
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertTrue

class DistribuicaoSobrasTest {

	private val PARAMETROS_PADRAO = ParametrosCalculo(
		versaoEsquema = 1,
		percentuais = ParametrosCalculo.Percentuais(
			essenciais = BigDecimal("0.50"),
			lazer = BigDecimal("0.30"),
		),
		tetos = ParametrosCalculo.Tetos(
			essenciais = Dinheiro("1300.00"),
			lazer = Dinheiro("700.00"),
		),
	)

	// AC #1: exemplos numéricos do projeto.
	@Test
	fun `restante 1193,08 com alternancias padrao`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("596.54"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("357.92"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro("238.62"))
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro.ZERO)
	}

	@Test
	fun `restante 7872,34 com alternancias padrao`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("7872.34"), PARAMETROS_PADRAO)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("1300.00"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("700.00"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro("5872.34"))
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro.ZERO)
	}

	// AC #2: soma sempre fecha no restante.
	@Test
	fun `soma essenciais mais lazer mais reservas fecha no restante em todos os cenarios`() {
		val restantes = listOf("0", "0.01", "100", "500", "1193.08", "1300", "5000", "7872.34", "10000")
		val combinacoes = listOf(
			true to true,
			false to true,
			true to false,
			false to false,
		)

		for (r in restantes) {
			for ((investir, lazer) in combinacoes) {
				val resultado = DistribuicaoSobras.calcular(Dinheiro(r), PARAMETROS_PADRAO, investir = investir, lazer = lazer)
				val soma = resultado.essenciais.sum(resultado.lazer).sum(resultado.reservas)

				assertThat(soma).isEqualByComparingTo(Dinheiro(r))
			}
		}
	}

	// AC #3: restante == 0 → tudo zero, déficit zero.
	@Test
	fun `restante zero distribui zero em todas as categorias e deficit zero`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro.ZERO, PARAMETROS_PADRAO)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro.ZERO)
	}

	// AC #4: restante < 0 → tudo zero, déficit = |restante|.
	@Test
	fun `restante negativo expoe deficit igual ao valor absoluto e zera categorias`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro.allowNegative("-100.00"), PARAMETROS_PADRAO)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro("100.00"))
	}

	@Test
	fun `deficit usa o valor absoluto do restante negativo em varios cenarios`() {
		val cenarios = listOf("-1.00", "-50.00", "-100.50", "-1193.08", "-7872.34")

		for (negativo in cenarios) {
			val resultado = DistribuicaoSobras.calcular(Dinheiro.allowNegative(negativo), PARAMETROS_PADRAO)

			assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro(negativo.replace("-", "")))
		}
	}

	@Test
	fun `investir desligado redistribui as reservas 70 30 entre essenciais e lazer`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = false, lazer = true)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("763.57"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("429.51"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro.ZERO)
	}

	@Test
	fun `investir desligado limita lazer ao teto e manda o excedente para essenciais sem teto`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("5000.00"), PARAMETROS_PADRAO, investir = false, lazer = true)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("4300.00"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("700.00"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro.ZERO)
	}

	@Test
	fun `investir desligado usa proporcao 70 30 fixa independente dos percentuais do snapshot`() {
		val parametros = PARAMETROS_PADRAO.copy(
			percentuais = ParametrosCalculo.Percentuais(
				essenciais = BigDecimal("0.50"),
				lazer = BigDecimal("0.40"),
			),
		)

		val resultado = DistribuicaoSobras.calcular(Dinheiro("1000.00"), parametros, investir = false, lazer = true)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("570.00"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("430.00"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro.ZERO)
	}

	@Test
	fun `lazer desligado divide o lazer ao meio entre essenciais e reservas`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = true, lazer = false)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("775.50"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro("417.58"))
	}

	@Test
	fun `lazer desligado limita essenciais ao teto e manda o excedente para reservas`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("5000.00"), PARAMETROS_PADRAO, investir = true, lazer = false)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("1300.00"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro("3700.00"))
	}

	// AC #7: investir=false, lazer=false → tudo em essenciais, sem teto.
	@Test
	fun `investir false e lazer false aloca o restante todo em essenciais sem teto`() {
		val resultado1 = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = false, lazer = false)
		val resultado2 = DistribuicaoSobras.calcular(Dinheiro("7872.34"), PARAMETROS_PADRAO, investir = false, lazer = false)

		assertThat(resultado1.essenciais).isEqualByComparingTo(Dinheiro("1193.08"))
		assertThat(resultado1.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado1.reservas).isEqualByComparingTo(Dinheiro.ZERO)

		assertThat(resultado2.essenciais).isEqualByComparingTo(Dinheiro("7872.34"))
		assertThat(resultado2.lazer).isEqualByComparingTo(Dinheiro.ZERO)
		assertThat(resultado2.reservas).isEqualByComparingTo(Dinheiro.ZERO)
	}

	// AC #8: a fábrica não expõe parâmetro para essenciais — a invariante
	// "essenciais sempre ligado" é parte do algoritmo, então não há valor
	// inválido a rejeitar. Verificamos comportamentalmente: para qualquer
	// combinação de alternâncias e restante positivo, essenciais é positivo.
	@Test
	fun `essenciais sempre recebe valor positivo quando restante positivo`() {
		val restantes = listOf("0.01", "100.00", "1193.08", "7872.34")
		val combinacoes = listOf(
			true to true,
			false to true,
			true to false,
			false to false,
		)

		for (r in restantes) {
			for ((investir, lazer) in combinacoes) {
				val resultado = DistribuicaoSobras.calcular(Dinheiro(r), PARAMETROS_PADRAO, investir = investir, lazer = lazer)

				assertTrue(resultado.essenciais.compareTo(Dinheiro.ZERO) > 0)
			}
		}
	}

	// AC #9: determinístico.
	@Test
	fun `calcular e deterministico nas mesmas entradas`() {
		val resultado1 = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = false, lazer = true)
		val resultado2 = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = false, lazer = true)

		assertThat(resultado1.essenciais).isEqualByComparingTo(resultado2.essenciais)
		assertThat(resultado1.lazer).isEqualByComparingTo(resultado2.lazer)
		assertThat(resultado1.reservas).isEqualByComparingTo(resultado2.reservas)
		assertThat(resultado1.deficit).isEqualByComparingTo(resultado2.deficit)
	}

	// Garantia extra: o déficit é Dinheiro não negativo.
	@Test
	fun `deficit e Dinheiro nao negativo`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro.allowNegative("-50.00"), PARAMETROS_PADRAO)

		assertTrue(resultado.deficit.compareTo(Dinheiro.ZERO) > 0)
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro("50.00"))
	}

	@Test
	fun `categorias zeradas sao iguais a Dinheiro ZERO por compareTo`() {
		val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), PARAMETROS_PADRAO, investir = true, lazer = false)

		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro.ZERO)
	}

	// Task 8: a distribuição usa os percentuais e tetos do snapshot informado
	// (o snapshot gravado no mês), nunca valores fixos.
	@Test
	fun `usa percentuais e tetos do snapshot informado`() {
		val parametros = ParametrosCalculo(
			versaoEsquema = 1,
			percentuais = ParametrosCalculo.Percentuais(
				essenciais = BigDecimal("0.40"),
				lazer = BigDecimal("0.20"),
			),
			tetos = ParametrosCalculo.Tetos(
				essenciais = Dinheiro("900.00"),
				lazer = Dinheiro("400.00"),
			),
		)

		val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros)

		assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro("477.23"))
		assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro("238.62"))
		assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro("477.23"))
		assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro.ZERO)
	}
}
