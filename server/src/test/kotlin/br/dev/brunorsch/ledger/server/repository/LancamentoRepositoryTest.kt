package br.dev.brunorsch.ledger.server.repository

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.Lancamento
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteRepositorioTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import java.time.Instant
import java.util.UUID

@Import(LancamentoRepository::class)
class LancamentoRepositoryTest : SuporteRepositorioTest() {

	@Autowired
	lateinit var lancamentoRepository: LancamentoRepository

	private var usuarioId = 0L
	private var outroUsuarioId = 0L
	private var mesId = 0L
	private var mesOutroUsuarioId = 0L

	@BeforeEach
	fun inserirUsuariosEMeses() {
		usuarioId = inserirUsuario("repositorio-lancamento-1")
		outroUsuarioId = inserirUsuario("repositorio-lancamento-2")
		mesId = inserirMes(usuarioId, idPublico = MES_1).id!!
		mesOutroUsuarioId = inserirMes(outroUsuarioId, idPublico = MES_2).id!!
	}

	@Nested
	inner class Criar {

		@Test
		fun deveGravarDespesaPreservandoValorPagamentoEOrigem() {
			val pagoEm = Instant.parse("2026-10-02T09:30:00Z")
			val criada = lancamentoRepository.criar(
				mesId,
				usuarioId,
				LancamentoFixture.despesa(valor = Dinheiro("987654321098.76"), pago = true, pagoEm = pagoEm, origemGastoFixo = true),
			)

			val lida = lancamentoRepository.buscarPorIdPublicoEUsuario(criada.idPublico, usuarioId) as Lancamento.Despesa

			assertThat(lida.valor).isEqualByComparingTo(Dinheiro("987654321098.76"))
			assertThat(lida.pago).isTrue()
			assertThat(lida.pagoEm).isEqualTo(pagoEm)
			assertThat(lida.origemGastoFixo).isTrue()
		}

		@Test
		fun deveGravarReceita() {
			val criada = lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.receita(valor = Dinheiro("5000.00")))

			val lida = lancamentoRepository.buscarPorIdPublicoEUsuario(criada.idPublico, usuarioId)

			assertThat(lida).isInstanceOf(Lancamento.Receita::class.java)
			assertThat(lida!!.valor).isEqualByComparingTo(Dinheiro("5000.00"))
		}
	}

	@Nested
	inner class ListarPorMes {

		@Test
		fun deveRetornarOsLancamentosDoMesNaOrdemDeCriacao() {
			lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.receita(descricao = "Salário", idPublico = ID_1))
			lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.despesa(descricao = "Conta de luz", idPublico = ID_2))

			val lancamentos = lancamentoRepository.listarPorMes(mesId, usuarioId)

			assertThat(lancamentos).extracting<String> { it.descricao }.containsExactly("Salário", "Conta de luz")
		}

		@Test
		fun deveRetornarVazioQuandoMesForDeOutroUsuario() {
			lancamentoRepository.criar(mesOutroUsuarioId, outroUsuarioId, LancamentoFixture.despesa())

			val lancamentos = lancamentoRepository.listarPorMes(mesOutroUsuarioId, usuarioId)

			assertThat(lancamentos).isEmpty()
		}
	}

	@Nested
	inner class BuscarPorIdPublicoEUsuario {

		@Test
		fun deveRetornarNuloQuandoLancamentoForDeOutroUsuario() {
			val criado = lancamentoRepository.criar(mesOutroUsuarioId, outroUsuarioId, LancamentoFixture.despesa())

			val encontrado = lancamentoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)

			assertThat(encontrado).isNull()
		}
	}

	@Nested
	inner class Atualizar {

		@Test
		fun deveGravarDescricaoValorEPagamento() {
			val criada = lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.despesa()) as Lancamento.Despesa
			val pagoEm = Instant.parse("2026-10-03T10:00:00Z")

			lancamentoRepository.atualizar(
				criada.copy(descricao = "Energia", valor = Dinheiro("260.00"), pago = true, pagoEm = pagoEm),
				usuarioId,
			)

			val lida = lancamentoRepository.buscarPorIdPublicoEUsuario(criada.idPublico, usuarioId) as Lancamento.Despesa
			assertThat(lida.descricao).isEqualTo("Energia")
			assertThat(lida.valor).isEqualByComparingTo(Dinheiro("260.00"))
			assertThat(lida.pagoEm).isEqualTo(pagoEm)
		}

		@Test
		fun deveNaoAlterarQuandoLancamentoForDeOutroUsuario() {
			val criada = lancamentoRepository.criar(mesOutroUsuarioId, outroUsuarioId, LancamentoFixture.despesa(descricao = "Conta de luz"))

			lancamentoRepository.atualizar((criada as Lancamento.Despesa).copy(descricao = "Invadido"), usuarioId)

			assertThat(lancamentoRepository.buscarPorIdPublicoEUsuario(criada.idPublico, outroUsuarioId)!!.descricao).isEqualTo("Conta de luz")
		}
	}

	@Nested
	inner class ExisteOrigemGastoFixo {

		@Test
		fun deveRetornarVerdadeiroQuandoMesTiverDespesaDeGastoFixo() {
			lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.despesa(origemGastoFixo = true))

			assertThat(lancamentoRepository.existeOrigemGastoFixo(mesId, usuarioId)).isTrue()
		}

		@Test
		fun deveRetornarFalsoQuandoMesTiverSoLancamentosManuais() {
			lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.despesa(origemGastoFixo = false))

			assertThat(lancamentoRepository.existeOrigemGastoFixo(mesId, usuarioId)).isFalse()
		}

		@Test
		fun deveRetornarFalsoQuandoDespesaDeGastoFixoForDeOutroUsuario() {
			lancamentoRepository.criar(mesOutroUsuarioId, outroUsuarioId, LancamentoFixture.despesa(origemGastoFixo = true))

			assertThat(lancamentoRepository.existeOrigemGastoFixo(mesOutroUsuarioId, usuarioId)).isFalse()
		}
	}

	@Nested
	inner class RemoverPorIdPublicoEUsuario {

		@Test
		fun deveRemoverERetornarVerdadeiroQuandoLancamentoForDoUsuario() {
			val criado = lancamentoRepository.criar(mesId, usuarioId, LancamentoFixture.despesa())

			val removido = lancamentoRepository.removerPorIdPublicoEUsuario(criado.idPublico, usuarioId)

			assertThat(removido).isTrue()
			assertThat(lancamentoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)).isNull()
		}

		@Test
		fun deveRetornarFalsoSemRemoverQuandoLancamentoForDeOutroUsuario() {
			val criado = lancamentoRepository.criar(mesOutroUsuarioId, outroUsuarioId, LancamentoFixture.despesa())

			val removido = lancamentoRepository.removerPorIdPublicoEUsuario(criado.idPublico, usuarioId)

			assertThat(removido).isFalse()
			assertThat(lancamentoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, outroUsuarioId)).isNotNull()
		}
	}

	private companion object {
		val MES_1: UUID = UUID.fromString("00000000-0000-0000-0000-000000000051")
		val MES_2: UUID = UUID.fromString("00000000-0000-0000-0000-000000000052")
		val ID_1: UUID = UUID.fromString("00000000-0000-0000-0000-000000000053")
		val ID_2: UUID = UUID.fromString("00000000-0000-0000-0000-000000000054")
	}
}
