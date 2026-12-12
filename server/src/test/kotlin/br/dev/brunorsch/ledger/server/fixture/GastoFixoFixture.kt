package br.dev.brunorsch.ledger.server.fixture

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.GastoFixo
import br.dev.brunorsch.ledger.server.dto.CriarGastoFixoRequest
import java.util.UUID

object GastoFixoFixture {

	val ID_PUBLICO: UUID = UUID.fromString("00000000-0000-0000-0000-000000000004")

	fun gastoFixo(
		descricao: String = "Aluguel",
		valorPadrao: Dinheiro = Dinheiro("1500.00"),
		ativo: Boolean = true,
		id: Long? = 4L,
		idPublico: UUID = ID_PUBLICO,
	) = GastoFixo(descricao, valorPadrao, ativo, id, idPublico)

	fun criarRequest(
		descricao: String = "Aluguel",
		valorPadrao: Dinheiro = Dinheiro("1500.00"),
	) = CriarGastoFixoRequest(descricao, valorPadrao)
}
