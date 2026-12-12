package br.dev.brunorsch.ledger.server.domain

import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.RelogioFixture
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant

class LancamentoTest {

	@Nested
	inner class Construtor {

		@Test
		fun deveGerarIdPublicoProprioQuandoReceitaForCriadaSemId() {
			val primeira = Lancamento.Receita(Dinheiro("5000.00"), descricao = "Salário")
			val segunda = Lancamento.Receita(Dinheiro("5000.00"), descricao = "Salário")

			assertThat(primeira.id).isNull()
			assertThat(primeira.idPublico).isNotEqualTo(segunda.idPublico)
		}

		@Test
		fun deveGerarIdPublicoProprioQuandoDespesaForCriadaSemId() {
			val primeira = Lancamento.Despesa(Dinheiro("250.00"), pago = false, descricao = "Conta de luz")
			val segunda = Lancamento.Despesa(Dinheiro("250.00"), pago = false, descricao = "Conta de luz")

			assertThat(primeira.id).isNull()
			assertThat(primeira.idPublico).isNotEqualTo(segunda.idPublico)
		}
	}

	@Nested
	inner class ValidarValorMaiorQueZero {

		@Test
		fun deveAceitarQuandoValorForMaiorQueZero() {
			assertThatCode { Lancamento.validarValorMaiorQueZero(Dinheiro("10.00")) }.doesNotThrowAnyException()
		}

		@Test
		fun deveRejeitarComMensagemQuandoValorForZero() {
			assertThatThrownBy { Lancamento.validarValorMaiorQueZero(Dinheiro.ZERO) }
				.isInstanceOf(IllegalArgumentException::class.java)
				.hasMessage("valor deve ser maior que zero: 0.00")
		}
	}

	@Nested
	inner class AtualizarPago {

		private val pagoEmAnterior = Instant.parse("2026-10-02T10:00:00Z")

		@Test
		fun devePreencherPagoEmComAgoraQuandoMarcarComoPagoSemPagoEm() {
			val despesa = LancamentoFixture.despesa(pago = false)

			val atualizada = despesa.atualizarPago(novoPago = true, novoPagoEm = null, agora = RelogioFixture.AGORA)

			assertThat(atualizada.pago).isTrue()
			assertThat(atualizada.pagoEm).isEqualTo(RelogioFixture.AGORA)
		}

		@Test
		fun deveUsarOPagoEmInformadoQuandoMarcarComoPagoComPagoEm() {
			val despesa = LancamentoFixture.despesa(pago = false)

			val atualizada = despesa.atualizarPago(novoPago = true, novoPagoEm = pagoEmAnterior, agora = RelogioFixture.AGORA)

			assertThat(atualizada.pagoEm).isEqualTo(pagoEmAnterior)
		}

		@Test
		fun deveManterOPagoEmAtualQuandoContinuarPagoSemPagoEmInformado() {
			val despesa = LancamentoFixture.despesa(pago = true, pagoEm = pagoEmAnterior)

			val atualizada = despesa.atualizarPago(novoPago = true, novoPagoEm = null, agora = RelogioFixture.AGORA)

			assertThat(atualizada.pagoEm).isEqualTo(pagoEmAnterior)
		}

		@Test
		fun deveLimparPagoEmQuandoMarcarComoNaoPago() {
			val despesa = LancamentoFixture.despesa(pago = true, pagoEm = pagoEmAnterior)

			val atualizada = despesa.atualizarPago(novoPago = false, novoPagoEm = null, agora = RelogioFixture.AGORA)

			assertThat(atualizada.pago).isFalse()
			assertThat(atualizada.pagoEm).isNull()
		}

		@Test
		fun deveIgnorarOPagoEmInformadoQuandoMarcarComoNaoPago() {
			val despesa = LancamentoFixture.despesa(pago = false)

			val atualizada = despesa.atualizarPago(novoPago = false, novoPagoEm = pagoEmAnterior, agora = RelogioFixture.AGORA)

			assertThat(atualizada.pago).isFalse()
			assertThat(atualizada.pagoEm).isNull()
		}
	}
}
