package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.Lancamento
import br.dev.brunorsch.ledger.server.dto.AlterarLancamentoRequest
import br.dev.brunorsch.ledger.server.exception.LancamentoNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.MesNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.RelogioFixture
import br.dev.brunorsch.ledger.server.repository.LancamentoRepository
import br.dev.brunorsch.ledger.server.repository.MesRepository
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant

class LancamentoServiceTest {

	private val lancamentoRepository = mockk<LancamentoRepository>()
	private val mesRepository = mockk<MesRepository>()
	private val lancamentoService = LancamentoService(lancamentoRepository, mesRepository, RelogioFixture.relogio())

	private val mes = MesFixture.mes()

	@Nested
	inner class Criar {

		private val salvo = slot<Lancamento>()

		@BeforeEach
		fun configurarMes() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes
			every { lancamentoRepository.criar(mes.id!!, USUARIO_ID, capture(salvo)) } answers { thirdArg() }
		}

		@Test
		fun deveGravarDespesaNaoPagaSemDataQuandoRequestNaoInformarPago() {
			lancamentoService.criar(mes.idPublico, USUARIO_ID, LancamentoFixture.criarDespesaRequest())

			val despesa = salvo.captured as Lancamento.Despesa
			assertThat(despesa.pago).isFalse()
			assertThat(despesa.pagoEm).isNull()
			assertThat(despesa.valor).isEqualByComparingTo(Dinheiro("250.00"))
		}

		@Test
		fun deveGravarPagoEmComOInstanteDoRelogioQuandoDespesaForCriadaPagaSemData() {
			lancamentoService.criar(mes.idPublico, USUARIO_ID, LancamentoFixture.criarDespesaRequest(pago = true))

			assertThat((salvo.captured as Lancamento.Despesa).pagoEm).isEqualTo(RelogioFixture.AGORA)
		}

		@Test
		fun deveGravarAPagoEmInformadaQuandoDespesaForCriadaPagaComData() {
			val pagoEm = Instant.parse("2026-10-02T09:30:00Z")

			lancamentoService.criar(mes.idPublico, USUARIO_ID, LancamentoFixture.criarDespesaRequest(pago = true, pagoEm = pagoEm))

			assertThat((salvo.captured as Lancamento.Despesa).pagoEm).isEqualTo(pagoEm)
		}

		@Test
		fun deveGravarReceitaQuandoTipoForReceita() {
			lancamentoService.criar(mes.idPublico, USUARIO_ID, LancamentoFixture.criarReceitaRequest(valor = Dinheiro("5000.00")))

			assertThat(salvo.captured).isInstanceOf(Lancamento.Receita::class.java)
			assertThat(salvo.captured.valor).isEqualByComparingTo(Dinheiro("5000.00"))
		}

		@Test
		fun deveLancarValidacaoSemGravarQuandoValorForZero() {
			assertThatThrownBy {
				lancamentoService.criar(mes.idPublico, USUARIO_ID, LancamentoFixture.criarDespesaRequest(valor = Dinheiro("0.00")))
			}.isInstanceOf(ValidacaoException::class.java)
			verify(exactly = 0) { lancamentoRepository.criar(any(), any(), any()) }
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoMesForDeOutroUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy { lancamentoService.criar(mes.idPublico, OUTRO_USUARIO_ID, LancamentoFixture.criarDespesaRequest()) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveRetornarOsLancamentosDoMes() {
			val lancamentos = listOf(LancamentoFixture.receita(), LancamentoFixture.despesa())
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes
			every { lancamentoRepository.listarPorMes(mes.id!!, USUARIO_ID) } returns lancamentos

			val resultado = lancamentoService.listar(mes.idPublico, USUARIO_ID)

			assertThat(resultado).isEqualTo(lancamentos)
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoMesNaoExistir() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns null

			assertThatThrownBy { lancamentoService.listar(mes.idPublico, USUARIO_ID) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class Alterar {

		private val salvo = slot<Lancamento>()

		@BeforeEach
		fun configurarAtualizacao() {
			every { lancamentoRepository.atualizar(capture(salvo), USUARIO_ID) } just Runs
		}

		@Test
		fun deveManterOsCamposNaoInformadosQuandoAlterarSoADescricao() {
			val atual = LancamentoFixture.despesa(descricao = "Conta de luz", valor = Dinheiro("250.00"))
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual

			lancamentoService.alterar(atual.idPublico, USUARIO_ID, AlterarLancamentoRequest(descricao = "Energia"))

			assertThat(salvo.captured.descricao).isEqualTo("Energia")
			assertThat(salvo.captured.valor).isEqualByComparingTo(Dinheiro("250.00"))
			assertThat((salvo.captured as Lancamento.Despesa).pago).isFalse()
		}

		@Test
		fun deveMarcarComoPagoComOInstanteDoRelogioQuandoRequestNaoInformarData() {
			val atual = LancamentoFixture.despesa(pago = false)
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual

			lancamentoService.alterar(atual.idPublico, USUARIO_ID, AlterarLancamentoRequest(pago = true))

			val despesa = salvo.captured as Lancamento.Despesa
			assertThat(despesa.pago).isTrue()
			assertThat(despesa.pagoEm).isEqualTo(RelogioFixture.AGORA)
		}

		@Test
		fun deveLimparPagoEmQuandoDespesaForDesmarcadaComoPaga() {
			val atual = LancamentoFixture.despesa(pago = true, pagoEm = Instant.parse("2026-10-02T09:30:00Z"))
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual

			lancamentoService.alterar(atual.idPublico, USUARIO_ID, AlterarLancamentoRequest(pago = false))

			assertThat((salvo.captured as Lancamento.Despesa).pagoEm).isNull()
		}

		@Test
		fun deveAlterarValorQuandoLancamentoForReceita() {
			val atual = LancamentoFixture.receita(valor = Dinheiro("5000.00"))
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual

			lancamentoService.alterar(atual.idPublico, USUARIO_ID, AlterarLancamentoRequest(valor = Dinheiro("5200.00")))

			assertThat(salvo.captured).isInstanceOf(Lancamento.Receita::class.java)
			assertThat(salvo.captured.valor).isEqualByComparingTo(Dinheiro("5200.00"))
		}

		@Test
		fun deveLancarValidacaoSemAtualizarQuandoValorForZero() {
			val atual = LancamentoFixture.despesa()
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual

			assertThatThrownBy {
				lancamentoService.alterar(atual.idPublico, USUARIO_ID, AlterarLancamentoRequest(valor = Dinheiro("0.00")))
			}.isInstanceOf(ValidacaoException::class.java)
			verify(exactly = 0) { lancamentoRepository.atualizar(any(), any()) }
		}

		@Test
		fun deveLancarLancamentoNaoEncontradoQuandoLancamentoForDeOutroUsuario() {
			every { lancamentoRepository.buscarPorIdPublicoEUsuario(LancamentoFixture.ID_PUBLICO_DESPESA, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy {
				lancamentoService.alterar(LancamentoFixture.ID_PUBLICO_DESPESA, OUTRO_USUARIO_ID, AlterarLancamentoRequest())
			}.isInstanceOf(LancamentoNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveRemoverOLancamentoDoUsuario() {
			every { lancamentoRepository.removerPorIdPublicoEUsuario(LancamentoFixture.ID_PUBLICO_DESPESA, USUARIO_ID) } returns true

			lancamentoService.remover(LancamentoFixture.ID_PUBLICO_DESPESA, USUARIO_ID)

			verify(exactly = 1) { lancamentoRepository.removerPorIdPublicoEUsuario(LancamentoFixture.ID_PUBLICO_DESPESA, USUARIO_ID) }
		}

		@Test
		fun deveLancarLancamentoNaoEncontradoQuandoNadaForRemovido() {
			every { lancamentoRepository.removerPorIdPublicoEUsuario(LancamentoFixture.ID_PUBLICO_DESPESA, USUARIO_ID) } returns false

			assertThatThrownBy { lancamentoService.remover(LancamentoFixture.ID_PUBLICO_DESPESA, USUARIO_ID) }
				.isInstanceOf(LancamentoNaoEncontradoException::class.java)
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID
		const val OUTRO_USUARIO_ID = 2L
	}
}
