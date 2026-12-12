package br.dev.brunorsch.ledger.server.domain

import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class SumarioTest {

	@Nested
	inner class Calcular {

		@Test
		fun deveZerarTodosOsCamposQuandoNaoHouverLancamentos() {
			val resultado = Sumario.calcular(emptyList())

			assertSumario(resultado, receitas = "0.00", despesas = "0.00", aPagar = "0.00", restante = "0.00")
		}

		@Test
		fun deveSomarTodasAsReceitasQuandoHouverSoReceitas() {
			val lancamentos = listOf(LancamentoFixture.receita(valor = Dinheiro("1000.00")), LancamentoFixture.receita(valor = Dinheiro("200.50")))

			val resultado = Sumario.calcular(lancamentos)

			assertSumario(resultado, receitas = "1200.50", despesas = "0.00", aPagar = "0.00", restante = "1200.50")
		}

		@Test
		fun deveSomarDespesasPagasENaoPagasQuandoHouverSoDespesas() {
			val lancamentos = listOf(
				LancamentoFixture.despesa(valor = Dinheiro("300.00"), pago = true),
				LancamentoFixture.despesa(valor = Dinheiro("50.00"), pago = false),
			)

			val resultado = Sumario.calcular(lancamentos)

			assertThat(resultado.receitas).isEqualByComparingTo(Dinheiro.ZERO)
			assertThat(resultado.despesas).isEqualByComparingTo(Dinheiro("350.00"))
		}

		@Test
		fun deveSomarSoAsDespesasNaoPagasNoAPagar() {
			val lancamentos = listOf(
				LancamentoFixture.despesa(valor = Dinheiro("300.00"), pago = true),
				LancamentoFixture.despesa(valor = Dinheiro("50.00"), pago = false),
				LancamentoFixture.despesa(valor = Dinheiro("25.00"), pago = false),
			)

			val resultado = Sumario.calcular(lancamentos)

			assertThat(resultado.aPagar).isEqualByComparingTo(Dinheiro("75.00"))
			assertThat(resultado.despesas).isEqualByComparingTo(Dinheiro("375.00"))
		}

		@Test
		fun deveTerRestantePositivoQuandoReceitasSuperaremDespesas() {
			val lancamentos = listOf(
				LancamentoFixture.receita(valor = Dinheiro("1000.00")),
				LancamentoFixture.despesa(valor = Dinheiro("300.00"), pago = true),
			)

			val resultado = Sumario.calcular(lancamentos)

			assertThat(resultado.restante).isEqualByComparingTo(Dinheiro("700.00"))
		}

		@Test
		fun deveTerRestanteNegativoQuandoDespesasSuperaremReceitas() {
			val lancamentos = listOf(
				LancamentoFixture.receita(valor = Dinheiro("500.00")),
				LancamentoFixture.despesa(valor = Dinheiro("800.00"), pago = false),
			)

			val resultado = Sumario.calcular(lancamentos)

			assertThat(resultado.restante).isEqualByComparingTo(Dinheiro.allowNegative("-300.00"))
		}

		@Test
		fun deveTirarADespesaDoAPagarSemMudarDespesasNemRestanteQuandoElaForPaga() {
			val naoPaga = LancamentoFixture.despesa(valor = Dinheiro("100.00"), pago = false)
			val paga = naoPaga.copy(pago = true)

			val antes = Sumario.calcular(listOf(naoPaga))
			val depois = Sumario.calcular(listOf(paga))

			assertThat(antes.aPagar).isEqualByComparingTo(Dinheiro("100.00"))
			assertThat(depois.aPagar).isEqualByComparingTo(Dinheiro.ZERO)
			assertThat(depois.despesas).isEqualByComparingTo(antes.despesas)
			assertThat(depois.restante).isEqualByComparingTo(antes.restante)
		}

		@Test
		fun deveRecalcularQuandoUmLancamentoForAdicionado() {
			val salario = LancamentoFixture.receita(valor = Dinheiro("100.00"))
			val extra = LancamentoFixture.receita(valor = Dinheiro("50.00"))

			val antes = Sumario.calcular(listOf(salario))
			val depois = Sumario.calcular(listOf(salario, extra))

			assertThat(antes.receitas).isEqualByComparingTo(Dinheiro("100.00"))
			assertThat(depois.receitas).isEqualByComparingTo(Dinheiro("150.00"))
			assertThat(antes.restante).isEqualByComparingTo(Dinheiro("100.00"))
			assertThat(depois.restante).isEqualByComparingTo(Dinheiro("150.00"))
		}

		@Test
		fun deveRecalcularQuandoUmLancamentoForRemovido() {
			val salario = LancamentoFixture.receita(valor = Dinheiro("100.00"))
			val extra = LancamentoFixture.receita(valor = Dinheiro("50.00"))

			val antes = Sumario.calcular(listOf(salario, extra))
			val depois = Sumario.calcular(listOf(salario))

			assertThat(antes.receitas).isEqualByComparingTo(Dinheiro("150.00"))
			assertThat(depois.receitas).isEqualByComparingTo(Dinheiro("100.00"))
		}

		@Test
		fun deveRetornarOMesmoResultadoQuandoCalcularDuasVezesComOsMesmosLancamentos() {
			val lancamentos = listOf(
				LancamentoFixture.receita(valor = Dinheiro("5000.00")),
				LancamentoFixture.despesa(valor = Dinheiro("1500.00"), pago = true),
				LancamentoFixture.despesa(valor = Dinheiro("100.00"), pago = false),
			)

			val primeiro = Sumario.calcular(lancamentos)
			val segundo = Sumario.calcular(lancamentos)

			assertThat(segundo.receitas).isEqualByComparingTo(primeiro.receitas)
			assertThat(segundo.despesas).isEqualByComparingTo(primeiro.despesas)
			assertThat(segundo.aPagar).isEqualByComparingTo(primeiro.aPagar)
			assertThat(segundo.restante).isEqualByComparingTo(primeiro.restante)
		}

		@Test
		fun deveCalcularTodosOsCamposQuandoHouverReceitasEDespesasPagasENaoPagas() {
			val lancamentos = listOf(
				LancamentoFixture.receita(valor = Dinheiro("5000.00")),
				LancamentoFixture.receita(valor = Dinheiro("200.00")),
				LancamentoFixture.despesa(valor = Dinheiro("1500.00"), pago = true),
				LancamentoFixture.despesa(valor = Dinheiro("300.00"), pago = true),
				LancamentoFixture.despesa(valor = Dinheiro("100.00"), pago = false),
				LancamentoFixture.despesa(valor = Dinheiro("50.00"), pago = false),
			)

			val resultado = Sumario.calcular(lancamentos)

			assertSumario(resultado, receitas = "5200.00", despesas = "1950.00", aPagar = "150.00", restante = "3250.00")
		}

		private fun assertSumario(resultado: Sumario, receitas: String, despesas: String, aPagar: String, restante: String) {
			assertThat(resultado.receitas).isEqualByComparingTo(Dinheiro(receitas))
			assertThat(resultado.despesas).isEqualByComparingTo(Dinheiro(despesas))
			assertThat(resultado.aPagar).isEqualByComparingTo(Dinheiro(aPagar))
			assertThat(resultado.restante).isEqualByComparingTo(Dinheiro.allowNegative(restante))
		}
	}
}
