package br.dev.brunorsch.ledger.server.fixture

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.Lancamento
import br.dev.brunorsch.ledger.server.domain.TipoLancamento
import br.dev.brunorsch.ledger.server.dto.CriarLancamentoRequest
import java.time.Instant
import java.util.UUID

object LancamentoFixture {

	val ID_PUBLICO_DESPESA: UUID = UUID.fromString("00000000-0000-0000-0000-000000000002")
	val ID_PUBLICO_RECEITA: UUID = UUID.fromString("00000000-0000-0000-0000-000000000003")

	fun despesa(
		valor: Dinheiro = Dinheiro("250.00"),
		pago: Boolean = false,
		descricao: String = "Conta de luz",
		pagoEm: Instant? = null,
		origemGastoFixo: Boolean = false,
		id: Long? = 2L,
		idPublico: UUID = ID_PUBLICO_DESPESA,
	) = Lancamento.Despesa(valor, pago, descricao, pagoEm, origemGastoFixo, id, idPublico)

	fun receita(
		valor: Dinheiro = Dinheiro("5000.00"),
		descricao: String = "Salário",
		id: Long? = 3L,
		idPublico: UUID = ID_PUBLICO_RECEITA,
	) = Lancamento.Receita(valor, descricao, id, idPublico)

	fun criarDespesaRequest(
		descricao: String = "Conta de luz",
		valor: Dinheiro = Dinheiro("250.00"),
		pago: Boolean? = null,
		pagoEm: Instant? = null,
	) = CriarLancamentoRequest(TipoLancamento.DESPESA, descricao, valor, pago, pagoEm)

	fun criarReceitaRequest(
		descricao: String = "Salário",
		valor: Dinheiro = Dinheiro("5000.00"),
	) = CriarLancamentoRequest(TipoLancamento.RECEITA, descricao, valor)
}
