package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.GastoFixo
import br.dev.brunorsch.ledger.server.dto.AlterarGastoFixoRequest
import br.dev.brunorsch.ledger.server.exception.GastoFixoNaoEncontradoException
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.repository.GastoFixoRepository
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class GastoFixoServiceTest {

	private val gastoFixoRepository = mockk<GastoFixoRepository>()
	private val gastoFixoService = GastoFixoService(gastoFixoRepository)

	@Nested
	inner class Criar {

		@Test
		fun deveSalvarGastoFixoAtivoComDescricaoEValorDoRequest() {
			val salvo = slot<GastoFixo>()
			every { gastoFixoRepository.criar(capture(salvo), USUARIO_ID) } answers { firstArg<GastoFixo>().copy(id = 4L) }

			val criado = gastoFixoService.criar(USUARIO_ID, GastoFixoFixture.criarRequest(descricao = "Internet", valorPadrao = Dinheiro("120.00")))

			assertThat(salvo.captured.descricao).isEqualTo("Internet")
			assertThat(salvo.captured.valorPadrao).isEqualByComparingTo(Dinheiro("120.00"))
			assertThat(salvo.captured.ativo).isTrue()
			assertThat(criado.id).isEqualTo(4L)
		}
	}

	@Nested
	inner class Listar {

		@Test
		fun deveRetornarOsGastosFixosAtivosDoUsuario() {
			val ativos = listOf(GastoFixoFixture.gastoFixo())
			every { gastoFixoRepository.listarAtivos(USUARIO_ID) } returns ativos

			val gastos = gastoFixoService.listar(USUARIO_ID)

			assertThat(gastos).isEqualTo(ativos)
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveManterOsCamposNaoInformadosQuandoAlterarSoOValor() {
			val atual = GastoFixoFixture.gastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00"))
			val salvo = slot<GastoFixo>()
			every { gastoFixoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual
			every { gastoFixoRepository.atualizar(capture(salvo), USUARIO_ID) } just Runs

			gastoFixoService.alterar(atual.idPublico, USUARIO_ID, AlterarGastoFixoRequest(valorPadrao = Dinheiro("1600.00")))

			assertThat(salvo.captured.descricao).isEqualTo("Aluguel")
			assertThat(salvo.captured.valorPadrao).isEqualByComparingTo(Dinheiro("1600.00"))
			assertThat(salvo.captured.ativo).isTrue()
		}

		@Test
		fun deveDesativarQuandoRequestInformarAtivoFalso() {
			val atual = GastoFixoFixture.gastoFixo()
			val salvo = slot<GastoFixo>()
			every { gastoFixoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, USUARIO_ID) } returns atual
			every { gastoFixoRepository.atualizar(capture(salvo), USUARIO_ID) } just Runs

			gastoFixoService.alterar(atual.idPublico, USUARIO_ID, AlterarGastoFixoRequest(ativo = false))

			assertThat(salvo.captured.ativo).isFalse()
		}

		@Test
		fun deveLancarNaoEncontradoSemAtualizarQuandoGastoFixoForDeOutroUsuario() {
			every { gastoFixoRepository.buscarPorIdPublicoEUsuario(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) } returns null

			assertThatThrownBy { gastoFixoService.alterar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID, AlterarGastoFixoRequest()) }
				.isInstanceOf(GastoFixoNaoEncontradoException::class.java)
			verify(exactly = 0) { gastoFixoRepository.atualizar(any(), any()) }
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveDesativarOGastoFixo() {
			every { gastoFixoRepository.desativar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) } returns true

			gastoFixoService.remover(GastoFixoFixture.ID_PUBLICO, USUARIO_ID)

			verify(exactly = 1) { gastoFixoRepository.desativar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) }
		}

		@Test
		fun deveLancarNaoEncontradoQuandoNenhumGastoFixoForDesativado() {
			every { gastoFixoRepository.desativar(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) } returns false

			assertThatThrownBy { gastoFixoService.remover(GastoFixoFixture.ID_PUBLICO, USUARIO_ID) }
				.isInstanceOf(GastoFixoNaoEncontradoException::class.java)
		}
	}

	private companion object {
		const val USUARIO_ID = 1L
	}
}
