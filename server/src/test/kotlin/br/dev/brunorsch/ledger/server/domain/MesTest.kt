package br.dev.brunorsch.ledger.server.domain

import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.LocalDate

class MesTest {

	@Nested
	inner class ValidarMesReferenciaPrimeiroDia {

		@Test
		fun deveAceitarQuandoForOPrimeiroDiaDoMes() {
			assertThatCode { Mes.validarMesReferenciaPrimeiroDia(LocalDate.of(2026, 10, 1)) }
				.doesNotThrowAnyException()
		}

		@Test
		fun deveRejeitarComMensagemClaraQuandoNaoForOPrimeiroDiaDoMes() {
			assertThatThrownBy { Mes.validarMesReferenciaPrimeiroDia(LocalDate.of(2026, 10, 15)) }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessageContaining("primeiro dia do mês")
				.hasMessageContaining("2026-10-15")
		}
	}
}
