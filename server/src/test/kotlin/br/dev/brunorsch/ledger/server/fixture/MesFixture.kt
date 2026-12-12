package br.dev.brunorsch.ledger.server.fixture

import br.dev.brunorsch.ledger.server.domain.Mes
import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.dto.CriarMesRequest
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

object MesFixture {

	const val USUARIO_ID = 1L

	val ID_PUBLICO: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")
	val MES_REFERENCIA: LocalDate = LocalDate.of(2026, 10, 1)

	fun mes(
		id: Long? = 1L,
		idPublico: UUID = ID_PUBLICO,
		usuarioId: Long = USUARIO_ID,
		mesReferencia: LocalDate = MES_REFERENCIA,
		parametrosCalculo: ParametrosCalculo = ParametrosCalculoFixture.parametrosCalculo(),
		alternarInvestir: Boolean = true,
		alternarLazer: Boolean = true,
		criadoEm: Instant = RelogioFixture.AGORA,
	) = Mes(id, idPublico, usuarioId, mesReferencia, parametrosCalculo, alternarInvestir, alternarLazer, criadoEm)

	fun criarRequest(
		mesReferencia: LocalDate = MES_REFERENCIA,
		parametrosCalculo: ParametrosCalculo = ParametrosCalculoFixture.parametrosCalculo(),
		alternarInvestir: Boolean = true,
		alternarLazer: Boolean = true,
	) = CriarMesRequest(mesReferencia, parametrosCalculo, alternarInvestir, alternarLazer)
}
