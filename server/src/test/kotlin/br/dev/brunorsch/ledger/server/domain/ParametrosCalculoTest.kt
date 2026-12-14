package br.dev.brunorsch.ledger.server.domain

import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.math.BigDecimal

class ParametrosCalculoTest {

	@Nested
	inner class Padrao {

		@Test
		fun deveTerOsPercentuaisETetosDoDocumento() {
			val padrao = ParametrosCalculo.PADRAO

			assertThat(padrao.versaoEsquema).isEqualTo(1)
			assertThat(padrao.percentuais.essenciais).isEqualByComparingTo(BigDecimal("0.50"))
			assertThat(padrao.percentuais.lazer).isEqualByComparingTo(BigDecimal("0.30"))
			assertThat(padrao.tetos.essenciais).isEqualByComparingTo(Dinheiro("1300.00"))
			assertThat(padrao.tetos.lazer).isEqualByComparingTo(Dinheiro("700.00"))
		}

		@Test
		fun deveSerValido() {
			assertThatCode { ParametrosCalculo.PADRAO.validar() }.doesNotThrowAnyException()
		}
	}

	@Nested
	inner class Validar {

		@Test
		fun deveAceitarQuandoParametrosForemOsDoDocumento() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo()

			assertThatCode { parametros.validar() }.doesNotThrowAnyException()
		}

		@ParameterizedTest(name = "essenciais {0}, lazer {1}")
		@CsvSource("0, 0", "1, 0", "0, 1", "0.70, 0.30", "0.5, 0.5")
		fun deveAceitarQuandoPercentuaisEstiveremNosLimites(essenciais: BigDecimal, lazer: BigDecimal) {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(percentualEssenciais = essenciais, percentualLazer = lazer)

			assertThatCode { parametros.validar() }.doesNotThrowAnyException()
		}

		@Test
		fun deveAceitarQuandoTetosForemZero() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(tetoEssenciais = Dinheiro.ZERO, tetoLazer = Dinheiro.ZERO)

			assertThatCode { parametros.validar() }.doesNotThrowAnyException()
		}

		@ParameterizedTest(name = "essenciais {0}, lazer {1}: rejeita {2}")
		@CsvSource(
			"-0.01, 0.30, percentuais.essenciais",
			"1.01, 0, percentuais.essenciais",
			"0.50, -0.10, percentuais.lazer",
			"0, 1.5, percentuais.lazer",
		)
		fun deveRejeitarIdentificandoOCampoQuandoPercentualEstiverForaDeZeroAUm(
			essenciais: BigDecimal,
			lazer: BigDecimal,
			campo: String,
		) {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(percentualEssenciais = essenciais, percentualLazer = lazer)

			assertThatThrownBy { parametros.validar() }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining(campo)
		}

		@Test
		fun deveRejeitarQuandoEssenciaisMaisLazerPassarDeCemPorCento() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(
				percentualEssenciais = BigDecimal("0.70"),
				percentualLazer = BigDecimal("0.31"),
			)

			assertThatThrownBy { parametros.validar() }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining("soma")
		}
	}
}
