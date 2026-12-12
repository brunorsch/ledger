package br.dev.brunorsch.ledger.server.domain

import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class GastoFixoTest {

	@Nested
	inner class Construtor {

		@Test
		fun deveNascerAtivoComIdPublicoProprioQuandoSoDescricaoEValorForemInformados() {
			val primeiro = GastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00"))
			val segundo = GastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00"))

			assertThat(primeiro.ativo).isTrue()
			assertThat(primeiro.id).isNull()
			assertThat(primeiro.idPublico).isNotEqualTo(segundo.idPublico)
		}
	}

	@Nested
	inner class ParaLancamento {

		@Test
		fun deveGerarDespesaNaoPagaDeOrigemGastoFixoComADescricaoEOValorPadrao() {
			val gastoFixo = GastoFixoFixture.gastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("250.50"))

			val despesa = gastoFixo.paraLancamento()

			assertThat(despesa.descricao).isEqualTo("Aluguel")
			assertThat(despesa.valor).isEqualByComparingTo(Dinheiro("250.50"))
			assertThat(despesa.pago).isFalse()
			assertThat(despesa.origemGastoFixo).isTrue()
		}
	}
}
