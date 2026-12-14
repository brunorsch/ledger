package br.dev.brunorsch.ledger.server.exception

import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ValidacaoExceptionTest {

	@Nested
	inner class Converter {

		@Test
		fun deveLancarValidacaoComAMesmaMensagemQuandoValidacaoLancarArgumentoInvalido() {
			assertThatThrownBy { ValidacaoException.converter { require(false) { "percentuais.lazer inválido" } } }
				.isInstanceOf(ValidacaoException::class.java)
				.hasMessage("percentuais.lazer inválido")
		}

		@Test
		fun deveNaoLancarQuandoValidacaoPassar() {
			assertThatCode { ValidacaoException.converter { require(true) } }.doesNotThrowAnyException()
		}
	}
}
