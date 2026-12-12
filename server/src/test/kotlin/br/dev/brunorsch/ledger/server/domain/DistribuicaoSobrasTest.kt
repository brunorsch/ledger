package br.dev.brunorsch.ledger.server.domain

import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal

class DistribuicaoSobrasTest {

	@Nested
	inner class Calcular {

		private val parametros = ParametrosCalculoFixture.parametrosCalculo()

		@Test
		fun deveDistribuirOExemploDoDocumentoQuandoRestanteFicarAbaixoDosTetos() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros)

			assertDistribuicao(resultado, essenciais = "596.54", lazer = "357.92", reservas = "238.62")
		}

		@Test
		fun deveDistribuirOExemploDoDocumentoQuandoRestantePassarDosTetos() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("7872.34"), parametros)

			assertDistribuicao(resultado, essenciais = "1300.00", lazer = "700.00", reservas = "5872.34")
		}

		@ParameterizedTest(name = "restante {0}, investir {1}, lazer {2}")
		@MethodSource("br.dev.brunorsch.ledger.server.domain.DistribuicaoSobrasTest#restantesComAlternancias")
		fun deveFecharASomaDasCategoriasNoRestante(restante: String, investir: Boolean, lazer: Boolean) {
			val resultado = DistribuicaoSobras.calcular(Dinheiro(restante), parametros, investir = investir, lazer = lazer)

			assertThat(resultado.essenciais.sum(resultado.lazer).sum(resultado.reservas))
				.isEqualByComparingTo(Dinheiro(restante))
		}

		@ParameterizedTest(name = "restante {0}, investir {1}, lazer {2}")
		@MethodSource("br.dev.brunorsch.ledger.server.domain.DistribuicaoSobrasTest#restantesPositivosComAlternancias")
		fun deveDarValorPositivoAEssenciaisQuandoRestanteForPositivo(restante: String, investir: Boolean, lazer: Boolean) {
			val resultado = DistribuicaoSobras.calcular(Dinheiro(restante), parametros, investir = investir, lazer = lazer)

			assertThat(resultado.essenciais).isGreaterThan(Dinheiro.ZERO)
		}

		@Test
		fun deveZerarCategoriasEDeficitQuandoRestanteForZero() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro.ZERO, parametros)

			assertDistribuicao(resultado, essenciais = "0.00", lazer = "0.00", reservas = "0.00")
		}

		@Test
		fun deveZerarCategoriasEExporDeficitQuandoRestanteForNegativo() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro.allowNegative("-100.00"), parametros)

			assertDistribuicao(resultado, essenciais = "0.00", lazer = "0.00", reservas = "0.00", deficit = "100.00")
		}

		@ParameterizedTest(name = "restante {0} expõe déficit {1}")
		@CsvSource("-1.00, 1.00", "-50.00, 50.00", "-100.50, 100.50", "-1193.08, 1193.08", "-7872.34, 7872.34")
		fun deveExporDeficitIgualAoValorAbsolutoQuandoRestanteForNegativo(restante: String, deficit: String) {
			val resultado = DistribuicaoSobras.calcular(Dinheiro.allowNegative(restante), parametros)

			assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro(deficit))
		}

		@Test
		fun deveRedistribuirAsReservas70Por30EntreEssenciaisELazerQuandoInvestirEstiverDesligado() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros, investir = false, lazer = true)

			assertDistribuicao(resultado, essenciais = "763.57", lazer = "429.51", reservas = "0.00")
		}

		@Test
		fun deveLimitarLazerAoTetoEMandarOExcedenteParaEssenciaisSemTetoQuandoInvestirEstiverDesligado() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("5000.00"), parametros, investir = false, lazer = true)

			assertDistribuicao(resultado, essenciais = "4300.00", lazer = "700.00", reservas = "0.00")
		}

		@Test
		fun deveUsarAProporcao70Por30FixaQuandoInvestirEstiverDesligadoComOutrosPercentuais() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(percentualLazer = BigDecimal("0.40"))

			val resultado = DistribuicaoSobras.calcular(Dinheiro("1000.00"), parametros, investir = false, lazer = true)

			assertDistribuicao(resultado, essenciais = "570.00", lazer = "430.00", reservas = "0.00")
		}

		@Test
		fun deveDividirOLazerAoMeioEntreEssenciaisEReservasQuandoLazerEstiverDesligado() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros, investir = true, lazer = false)

			assertDistribuicao(resultado, essenciais = "775.50", lazer = "0.00", reservas = "417.58")
		}

		@Test
		fun deveLimitarEssenciaisAoTetoEMandarOExcedenteParaReservasQuandoLazerEstiverDesligado() {
			val resultado = DistribuicaoSobras.calcular(Dinheiro("5000.00"), parametros, investir = true, lazer = false)

			assertDistribuicao(resultado, essenciais = "1300.00", lazer = "0.00", reservas = "3700.00")
		}

		@ParameterizedTest(name = "restante {0}")
		@ValueSource(strings = ["1193.08", "7872.34"])
		fun deveAlocarORestanteTodoEmEssenciaisSemTetoQuandoInvestirELazerEstiveremDesligados(restante: String) {
			val resultado = DistribuicaoSobras.calcular(Dinheiro(restante), parametros, investir = false, lazer = false)

			assertDistribuicao(resultado, essenciais = restante, lazer = "0.00", reservas = "0.00")
		}

		@Test
		fun deveUsarOsPercentuaisETetosDoSnapshotInformado() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(
				percentualEssenciais = BigDecimal("0.40"),
				percentualLazer = BigDecimal("0.20"),
				tetoEssenciais = Dinheiro("900.00"),
				tetoLazer = Dinheiro("400.00"),
			)

			val resultado = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros)

			assertDistribuicao(resultado, essenciais = "477.23", lazer = "238.62", reservas = "477.23")
		}

		@Test
		fun deveRetornarOMesmoResultadoQuandoCalcularDuasVezesComAsMesmasEntradas() {
			val primeiro = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros, investir = false, lazer = true)
			val segundo = DistribuicaoSobras.calcular(Dinheiro("1193.08"), parametros, investir = false, lazer = true)

			assertThat(segundo.essenciais).isEqualByComparingTo(primeiro.essenciais)
			assertThat(segundo.lazer).isEqualByComparingTo(primeiro.lazer)
			assertThat(segundo.reservas).isEqualByComparingTo(primeiro.reservas)
			assertThat(segundo.deficit).isEqualByComparingTo(primeiro.deficit)
		}

		private fun assertDistribuicao(
			resultado: DistribuicaoSobras,
			essenciais: String,
			lazer: String,
			reservas: String,
			deficit: String = "0.00",
		) {
			assertThat(resultado.essenciais).isEqualByComparingTo(Dinheiro(essenciais))
			assertThat(resultado.lazer).isEqualByComparingTo(Dinheiro(lazer))
			assertThat(resultado.reservas).isEqualByComparingTo(Dinheiro(reservas))
			assertThat(resultado.deficit).isEqualByComparingTo(Dinheiro(deficit))
		}
	}

	companion object {

		private val ALTERNANCIAS = listOf(true to true, false to true, true to false, false to false)

		@JvmStatic
		fun restantesComAlternancias(): List<Arguments> =
			combinarComAlternancias("0", "0.01", "100", "500", "1193.08", "1300", "5000", "7872.34", "10000")

		@JvmStatic
		fun restantesPositivosComAlternancias(): List<Arguments> =
			combinarComAlternancias("0.01", "100.00", "1193.08", "7872.34")

		private fun combinarComAlternancias(vararg restantes: String): List<Arguments> =
			restantes.flatMap { restante ->
				ALTERNANCIAS.map { (investir, lazer) -> Arguments.of(restante, investir, lazer) }
			}
	}
}
