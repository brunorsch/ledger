package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.Lancamento
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.RelogioFixture
import br.dev.brunorsch.ledger.server.repository.LancamentoRepository
import br.dev.brunorsch.ledger.server.repository.MesRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class LancamentoServiceTest {

	private val lancamentoRepository = mockk<LancamentoRepository>()
	private val mesRepository = mockk<MesRepository>()
	private val lancamentoService = LancamentoService(lancamentoRepository, mesRepository, RelogioFixture.relogio())

	@Nested
	inner class Criar {

		@Test
		fun deveGravarPagoEmComOInstanteDoRelogioQuandoDespesaForCriadaPagaSemData() {
			val mes = MesFixture.mes()
			val salvo = slot<Lancamento>()
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, MesFixture.USUARIO_ID) } returns mes
			every { lancamentoRepository.criar(mes.id!!, MesFixture.USUARIO_ID, capture(salvo)) } answers { thirdArg() }

			lancamentoService.criar(mes.idPublico, MesFixture.USUARIO_ID, LancamentoFixture.criarDespesaRequest(pago = true))

			assertThat((salvo.captured as Lancamento.Despesa).pagoEm).isEqualTo(RelogioFixture.AGORA)
		}
	}
}
