package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.Lancamento
import br.dev.brunorsch.ledger.server.domain.Mes
import br.dev.brunorsch.ledger.server.dto.AlterarAlternanciasRequest
import br.dev.brunorsch.ledger.server.exception.MesJaExisteException
import br.dev.brunorsch.ledger.server.exception.MesNaoEncontradoException
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.fixture.RelogioFixture
import br.dev.brunorsch.ledger.server.repository.GastoFixoRepository
import br.dev.brunorsch.ledger.server.repository.LancamentoRepository
import br.dev.brunorsch.ledger.server.repository.MesRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.dao.DuplicateKeyException
import java.math.BigDecimal
import java.time.LocalDate

class MesServiceTest {

	private val mesRepository = mockk<MesRepository>()
	private val lancamentoRepository = mockk<LancamentoRepository>()
	private val gastoFixoRepository = mockk<GastoFixoRepository>()
	private val mesService = MesService(mesRepository, lancamentoRepository, gastoFixoRepository, RelogioFixture.relogio())

	private val mes = MesFixture.mes()

	@Nested
	inner class Criar {

		private val mesSalvo = slot<Mes>()
		private val lancamentosGerados = mutableListOf<Lancamento>()

		@BeforeEach
		fun configurarRepositorios() {
			every { mesRepository.save(capture(mesSalvo)) } answers { firstArg<Mes>().copy(id = 1L) }
			every { lancamentoRepository.existeOrigemGastoFixo(1L, USUARIO_ID) } returns false
			every { gastoFixoRepository.listarAtivos(USUARIO_ID) } returns emptyList()
			every { lancamentoRepository.criar(1L, USUARIO_ID, capture(lancamentosGerados)) } answers { thirdArg() }
		}

		@Test
		fun deveSalvarMesComOsDadosDoRequestECriadoEmDoRelogio() {
			val request = MesFixture.criarRequest(alternarLazer = false)

			mesService.criar(request, USUARIO_ID)

			assertThat(mesSalvo.captured.usuarioId).isEqualTo(USUARIO_ID)
			assertThat(mesSalvo.captured.mesReferencia).isEqualTo(request.mesReferencia)
			assertThat(mesSalvo.captured.parametrosCalculo).isEqualTo(request.parametrosCalculo)
			assertThat(mesSalvo.captured.alternarInvestir).isTrue()
			assertThat(mesSalvo.captured.alternarLazer).isFalse()
			assertThat(mesSalvo.captured.criadoEm).isEqualTo(RelogioFixture.AGORA)
		}

		@Test
		fun deveGerarDespesaNaoPagaParaCadaGastoFixoAtivo() {
			every { gastoFixoRepository.listarAtivos(USUARIO_ID) } returns listOf(
				GastoFixoFixture.gastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00")),
				GastoFixoFixture.gastoFixo(descricao = "Internet", valorPadrao = Dinheiro("120.00")),
			)

			mesService.criar(MesFixture.criarRequest(), USUARIO_ID)

			assertThat(lancamentosGerados).hasSize(2)
			assertThat(lancamentosGerados.map { it.descricao }).containsExactly("Aluguel", "Internet")
			assertThat(lancamentosGerados).allSatisfy { lancamento ->
				val despesa = lancamento as Lancamento.Despesa
				assertThat(despesa.pago).isFalse()
				assertThat(despesa.origemGastoFixo).isTrue()
			}
		}

		@Test
		fun deveLancarMesJaExisteSemGerarLancamentosQuandoBancoRejeitarMesDuplicado() {
			every { mesRepository.save(any<Mes>()) } throws DuplicateKeyException("uk_meses_usuario_mes_referencia")

			assertThatThrownBy { mesService.criar(MesFixture.criarRequest(), USUARIO_ID) }
				.isInstanceOf(MesJaExisteException::class.java)
			verify(exactly = 0) { lancamentoRepository.criar(any(), any(), any()) }
		}

		@Test
		fun deveLancarValidacaoSemSalvarQuandoMesReferenciaNaoForPrimeiroDia() {
			val request = MesFixture.criarRequest(mesReferencia = LocalDate.of(2026, 10, 15))

			assertThatThrownBy { mesService.criar(request, USUARIO_ID) }
				.isInstanceOf(ValidacaoException::class.java)
			verify(exactly = 0) { mesRepository.save(any<Mes>()) }
		}

		@Test
		fun deveLancarValidacaoSemSalvarQuandoParametrosForemInvalidos() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(
				percentualEssenciais = BigDecimal("0.80"),
				percentualLazer = BigDecimal("0.30"),
			)

			assertThatThrownBy { mesService.criar(MesFixture.criarRequest(parametrosCalculo = parametros), USUARIO_ID) }
				.isInstanceOf(ValidacaoException::class.java)
			verify(exactly = 0) { mesRepository.save(any<Mes>()) }
		}
	}

	@Nested
	inner class GerarLancamentosDeGastosFixos {

		@Test
		fun deveNaoGerarLancamentosQuandoMesJaTiverLancamentosDeGastoFixo() {
			every { lancamentoRepository.existeOrigemGastoFixo(1L, USUARIO_ID) } returns true

			mesService.gerarLancamentosDeGastosFixos(1L, USUARIO_ID)

			verify(exactly = 0) { gastoFixoRepository.listarAtivos(any()) }
			verify(exactly = 0) { lancamentoRepository.criar(any(), any(), any()) }
		}
	}

	@Nested
	inner class ObterPorIdPublico {

		@Test
		fun deveRetornarOMesDoUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes

			val resultado = mesService.obterPorIdPublico(mes.idPublico, USUARIO_ID)

			assertThat(resultado).isEqualTo(mes)
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoMesForDeOutroUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy { mesService.obterPorIdPublico(mes.idPublico, OUTRO_USUARIO_ID) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class ObterUltimo {

		@Test
		fun deveRetornarOMesMaisRecenteDoUsuario() {
			every { mesRepository.findFirstByUsuarioIdOrderByMesReferenciaDesc(USUARIO_ID) } returns mes

			val resultado = mesService.obterUltimo(USUARIO_ID)

			assertThat(resultado).isEqualTo(mes)
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoUsuarioNaoTiverMeses() {
			every { mesRepository.findFirstByUsuarioIdOrderByMesReferenciaDesc(USUARIO_ID) } returns null

			assertThatThrownBy { mesService.obterUltimo(USUARIO_ID) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class ObterPorReferencia {

		@Test
		fun deveBuscarPeloPrimeiroDiaDoMesDaReferencia() {
			every { mesRepository.findByMesReferenciaAndUsuarioId(LocalDate.of(2026, 10, 1), USUARIO_ID) } returns mes

			val resultado = mesService.obterPorReferencia("2026-10", USUARIO_ID)

			assertThat(resultado).isEqualTo(mes)
		}

		@ParameterizedTest(name = "referência \"{0}\"")
		@ValueSource(strings = ["2026-13", "10-2026", "2026-1", "outubro"])
		fun deveLancarValidacaoQuandoReferenciaNaoEstiverNoFormatoAnoMes(referencia: String) {
			assertThatThrownBy { mesService.obterPorReferencia(referencia, USUARIO_ID) }
				.isInstanceOf(ValidacaoException::class.java)
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoNaoHouverMesNaReferencia() {
			every { mesRepository.findByMesReferenciaAndUsuarioId(LocalDate.of(2026, 11, 1), USUARIO_ID) } returns null

			assertThatThrownBy { mesService.obterPorReferencia("2026-11", USUARIO_ID) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class ObterSumario {

		@Test
		fun deveCalcularSumarioEDistribuicaoComOsLancamentosEParametrosDoMes() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes
			every { lancamentoRepository.listarPorMes(mes.id!!, USUARIO_ID) } returns listOf(
				LancamentoFixture.receita(valor = Dinheiro("5000.00")),
				LancamentoFixture.despesa(valor = Dinheiro("250.00"), pago = false),
			)

			val sumario = mesService.obterSumario(mes.idPublico, USUARIO_ID)

			assertThat(sumario.receitas).isEqualByComparingTo(Dinheiro("5000.00"))
			assertThat(sumario.despesas).isEqualByComparingTo(Dinheiro("250.00"))
			assertThat(sumario.aPagar).isEqualByComparingTo(Dinheiro("250.00"))
			assertThat(sumario.restante).isEqualByComparingTo(Dinheiro("4750.00"))
			assertThat(sumario.distribuicao.essenciais).isEqualByComparingTo(Dinheiro("1300.00"))
			assertThat(sumario.distribuicao.lazer).isEqualByComparingTo(Dinheiro("700.00"))
			assertThat(sumario.distribuicao.reservas).isEqualByComparingTo(Dinheiro("2750.00"))
		}

		@Test
		fun deveLancarMesNaoEncontradoQuandoMesForDeOutroUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy { mesService.obterSumario(mes.idPublico, OUTRO_USUARIO_ID) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
		}
	}

	@Nested
	inner class AlterarAlternancias {

		@Test
		fun deveAlterarSoAAlternanciaInformadaEManterOResto() {
			val mesSalvo = slot<Mes>()
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes
			every { mesRepository.save(capture(mesSalvo)) } answers { firstArg() }

			val alternancias = mesService.alterarAlternancias(mes.idPublico, USUARIO_ID, AlterarAlternanciasRequest(alternarLazer = false))

			assertThat(alternancias.alternarInvestir).isTrue()
			assertThat(alternancias.alternarLazer).isFalse()
			assertThat(mesSalvo.captured).isEqualTo(mes.copy(alternarLazer = false))
		}

		@Test
		fun deveLancarMesNaoEncontradoSemSalvarQuandoMesForDeOutroUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy {
				mesService.alterarAlternancias(mes.idPublico, OUTRO_USUARIO_ID, AlterarAlternanciasRequest(alternarLazer = false))
			}.isInstanceOf(MesNaoEncontradoException::class.java)
			verify(exactly = 0) { mesRepository.save(any<Mes>()) }
		}
	}

	@Nested
	inner class AlterarParametrosCalculo {

		private val novosParametros = ParametrosCalculoFixture.parametrosCalculo(
			percentualEssenciais = BigDecimal("0.40"),
			percentualLazer = BigDecimal("0.20"),
			tetoEssenciais = Dinheiro("900.00"),
			tetoLazer = Dinheiro("400.00"),
		)

		@Test
		fun deveSalvarOMesComOsNovosParametrosEManterOResto() {
			val mesSalvo = slot<Mes>()
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes
			every { mesRepository.save(capture(mesSalvo)) } answers { firstArg() }

			val alterado = mesService.alterarParametrosCalculo(mes.idPublico, USUARIO_ID, novosParametros)

			assertThat(alterado.parametrosCalculo).isEqualTo(novosParametros)
			assertThat(mesSalvo.captured).isEqualTo(mes.copy(parametrosCalculo = novosParametros))
		}

		@Test
		fun deveLancarValidacaoSemSalvarQuandoParametrosForemInvalidos() {
			val invalidos = ParametrosCalculoFixture.parametrosCalculo(percentualEssenciais = BigDecimal("-0.10"))
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, USUARIO_ID) } returns mes

			assertThatThrownBy { mesService.alterarParametrosCalculo(mes.idPublico, USUARIO_ID, invalidos) }
				.isInstanceOf(ValidacaoException::class.java)
				.hasMessageContaining("percentuais.essenciais")
			verify(exactly = 0) { mesRepository.save(any<Mes>()) }
		}

		@Test
		fun deveLancarMesNaoEncontradoSemSalvarQuandoMesForDeOutroUsuario() {
			every { mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, OUTRO_USUARIO_ID) } returns null

			assertThatThrownBy { mesService.alterarParametrosCalculo(mes.idPublico, OUTRO_USUARIO_ID, novosParametros) }
				.isInstanceOf(MesNaoEncontradoException::class.java)
			verify(exactly = 0) { mesRepository.save(any<Mes>()) }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID
		const val OUTRO_USUARIO_ID = 2L
	}
}
