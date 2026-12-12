package br.dev.brunorsch.ledger.server.domain

import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.math.BigDecimal
import kotlin.test.Test

class ParametrosCalculoTest {

	private fun parametros(
		essenciais: String = "0.50",
		lazer: String = "0.30",
		tetoEssenciais: Dinheiro = Dinheiro("1300.00"),
		tetoLazer: Dinheiro = Dinheiro("700.00"),
	) = ParametrosCalculo(
		versaoEsquema = 1,
		percentuais = ParametrosCalculo.Percentuais(
			essenciais = BigDecimal(essenciais),
			lazer = BigDecimal(lazer),
		),
		tetos = ParametrosCalculo.Tetos(
			essenciais = tetoEssenciais,
			lazer = tetoLazer,
		),
	)

	@Nested
	inner class Validar {

		@Test
		fun deveAceitarQuandoParametrosForemOsDoDocumento() {
			assertThatCode { parametros().validar() }.doesNotThrowAnyException()
		}

		@ParameterizedTest
		@CsvSource("0, 0", "1, 0", "0, 1", "0.70, 0.30", "0.5, 0.5")
		fun deveAceitarQuandoPercentuaisEstiveremNosLimites(essenciais: String, lazer: String) {
			assertThatCode { parametros(essenciais, lazer).validar() }.doesNotThrowAnyException()
		}

		@Test
		fun deveAceitarQuandoTetosForemZero() {
			val parametros = parametros(tetoEssenciais = Dinheiro.ZERO, tetoLazer = Dinheiro.ZERO)

			assertThatCode { parametros.validar() }.doesNotThrowAnyException()
		}

		@ParameterizedTest
		@CsvSource("-0.01, 0.30, percentuais.essenciais", "1.01, 0, percentuais.essenciais", "0.50, -0.10, percentuais.lazer", "0, 1.5, percentuais.lazer")
		fun deveRejeitarIdentificandoOCampoQuandoPercentualEstiverForaDeZeroAUm(essenciais: String, lazer: String, campo: String) {
			assertThatThrownBy { parametros(essenciais, lazer).validar() }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining(campo)
		}

		@Test
		fun deveRejeitarQuandoEssenciaisMaisLazerPassarDeCemPorCento() {
			assertThatThrownBy { parametros("0.70", "0.31").validar() }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining("soma")
		}
	}
}
