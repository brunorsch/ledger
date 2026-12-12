package br.dev.brunorsch.ledger.server.domain

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal

class DinheiroTest {

	@Nested
	inner class Invoke {

		@ParameterizedTest(name = "{0} vira {1}")
		@CsvSource(
			"10, 10.00",
			"10.5, 10.50",
			"10.50, 10.50",
			"10.005, 10.01",
			"10.004, 10.00",
			"0.124, 0.12",
			"0.125, 0.13",
			"0.135, 0.14",
		)
		fun deveNormalizarParaEscalaDoisComHalfUpQuandoCriado(entrada: String, esperado: String) {
			val dinheiro = Dinheiro(entrada)

			assertThat(dinheiro.valor.scale()).isEqualTo(2)
			assertThat(dinheiro.valor.toPlainString()).isEqualTo(esperado)
		}

		@Test
		fun deveSerIgualPorCompareToQuandoStringEBigDecimalTiveremEscalasDiferentes() {
			val deString = Dinheiro("1193.08")
			val deBigDecimal = Dinheiro(BigDecimal("1193.080"))

			assertThat(deString).isEqualByComparingTo(deBigDecimal)
		}

		@Test
		fun deveRejeitarIndicandoAllowNegativeQuandoStringForNegativa() {
			assertThatThrownBy { Dinheiro("-1.00") }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining("negativo")
				.hasMessageContaining("allowNegative")
		}

		@Test
		fun deveRejeitarIndicandoAllowNegativeQuandoBigDecimalForNegativo() {
			assertThatThrownBy { Dinheiro(BigDecimal("-0.01")) }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining("negativo")
				.hasMessageContaining("allowNegative")
		}
	}

	@Nested
	inner class AllowNegative {

		@ParameterizedTest(name = "{0} vira {1}")
		@CsvSource("-10, -10.00", "-10.5, -10.50", "-10.005, -10.01", "-1.234, -1.23")
		fun deveNormalizarParaEscalaDoisComHalfUpQuandoValorForNegativo(entrada: String, esperado: String) {
			val dinheiro = Dinheiro.allowNegative(entrada)

			assertThat(dinheiro.valor.scale()).isEqualTo(2)
			assertThat(dinheiro.valor.toPlainString()).isEqualTo(esperado)
		}

		@Test
		fun deveAceitarValorNegativoQuandoCriadoComBigDecimal() {
			val deficit = Dinheiro.allowNegative(BigDecimal("-5.00"))

			assertThat(deficit).isEqualByComparingTo(Dinheiro.allowNegative("-5.00"))
			assertThat(deficit).isLessThan(Dinheiro.ZERO)
		}
	}

	@Nested
	inner class Equals {

		@ParameterizedTest(name = "{0} e {1}")
		@CsvSource("10, 10.00", "2.0, 2.00", "2.00, 2.00")
		fun deveSerIgualComMesmoHashCodeQuandoValoresTiveremAMesmaGrandeza(deBigDecimal: BigDecimal, deString: String) {
			val primeiro = Dinheiro(deBigDecimal)
			val segundo = Dinheiro(deString)

			assertThat(primeiro).isEqualTo(segundo)
			assertThat(primeiro.hashCode()).isEqualTo(segundo.hashCode())
		}
	}

	@Nested
	inner class Sum {

		@Test
		fun deveSomarQuandoValoresForemPositivos() {
			val resultado = Dinheiro("10.00").sum(Dinheiro("0.25"))

			assertThat(resultado).isEqualByComparingTo(Dinheiro("10.25"))
		}

		@Test
		fun deveArredondarComHalfUpQuandoParcelaTiverMaisDeDuasCasas() {
			val resultado = Dinheiro("0.125").sum(Dinheiro.ZERO)

			assertThat(resultado).isEqualByComparingTo(Dinheiro("0.13"))
		}
	}

	@Nested
	inner class Subtract {

		@Test
		fun deveSubtrairQuandoResultadoNaoForNegativo() {
			val resultado = Dinheiro("10.00").subtract(Dinheiro("3.25"))

			assertThat(resultado).isEqualByComparingTo(Dinheiro("6.75"))
		}

		@Test
		fun deveRejeitarQuandoResultadoForNegativo() {
			assertThatThrownBy { Dinheiro("1.00").subtract(Dinheiro("2.00")) }
				.isInstanceOf(IllegalArgumentException::class.java)
		}
	}

	@Nested
	inner class SubtractAllowingNegative {

		@ParameterizedTest(name = "{0} - {1} = {2}")
		@CsvSource("5.00, 10.00, -5.00", "5.00, 5.00, 0.00", "10.00, 3.00, 7.00")
		fun deveSubtrairAdmitindoResultadoNegativo(minuendo: String, subtraendo: String, esperado: String) {
			val resultado = Dinheiro(minuendo).subtractAllowingNegative(Dinheiro(subtraendo))

			assertThat(resultado).isEqualByComparingTo(Dinheiro.allowNegative(esperado))
		}
	}

	@Nested
	inner class Multiply {

		@Test
		fun deveArredondarComHalfUpQuandoProdutoTiverMaisDeDuasCasas() {
			val resultado = Dinheiro("1.11").multiply(BigDecimal("2.5"))

			assertThat(resultado).isEqualByComparingTo(Dinheiro("2.78"))
		}
	}

	@Nested
	inner class Divide {

		@ParameterizedTest(name = "{0} / {1} = {2}")
		@CsvSource("10.00, 3, 3.33", "1.00, 8, 0.13")
		fun deveDividirComAEscalaInformadaEHalfUp(dividendo: String, divisor: BigDecimal, esperado: String) {
			val resultado = Dinheiro(dividendo).divide(divisor, 2)

			assertThat(resultado).isEqualByComparingTo(Dinheiro(esperado))
		}
	}

	@Nested
	inner class Min {

		@ParameterizedTest(name = "min({0}, {1}) = {2}")
		@CsvSource("10.00, 20.00, 10.00", "20.00, 10.00, 10.00", "10.00, 10.00, 10.00")
		fun deveRetornarOMenorValor(primeiro: String, segundo: String, esperado: String) {
			val resultado = Dinheiro(primeiro).min(Dinheiro(segundo))

			assertThat(resultado).isEqualByComparingTo(Dinheiro(esperado))
		}
	}

	@Nested
	inner class Abs {

		@ParameterizedTest(name = "|{0}| = {1}")
		@CsvSource("5.00, 5.00", "0.00, 0.00", "-5.00, 5.00")
		fun deveRetornarOValorAbsoluto(entrada: String, esperado: String) {
			val resultado = Dinheiro.allowNegative(entrada).abs()

			assertThat(resultado).isEqualByComparingTo(Dinheiro(esperado))
		}
	}

	@Nested
	inner class Zero {

		@ParameterizedTest(name = "ZERO e {0}")
		@ValueSource(strings = ["0", "0.0", "0.00"])
		fun deveSerIgualPorCompareToQuandoComparadoComQualquerZero(zero: String) {
			assertThat(Dinheiro.ZERO).isEqualByComparingTo(Dinheiro(zero))
		}
	}
}
