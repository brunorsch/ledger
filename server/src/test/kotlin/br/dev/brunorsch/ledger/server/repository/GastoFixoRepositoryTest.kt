package br.dev.brunorsch.ledger.server.repository

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteRepositorioTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import java.util.UUID

@Import(GastoFixoRepository::class)
class GastoFixoRepositoryTest : SuporteRepositorioTest() {

	@Autowired
	lateinit var gastoFixoRepository: GastoFixoRepository

	private var usuarioId = 0L
	private var outroUsuarioId = 0L

	@BeforeEach
	fun inserirUsuarios() {
		usuarioId = inserirUsuario("repositorio-gasto-fixo-1")
		outroUsuarioId = inserirUsuario("repositorio-gasto-fixo-2")
	}

	@Nested
	inner class Criar {

		@Test
		fun deveGravarEDevolverComIdPreservandoOValorEmNumeric() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(valorPadrao = Dinheiro("123456789012.34")), usuarioId)

			val lido = gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)!!

			assertThat(criado.id).isNotNull()
			assertThat(lido.valorPadrao).isEqualByComparingTo(Dinheiro("123456789012.34"))
			assertThat(lido.descricao).isEqualTo("Aluguel")
			assertThat(lido.ativo).isTrue()
		}
	}

	@Nested
	inner class ListarAtivos {

		@Test
		fun deveRetornarSoOsGastosAtivosDoUsuarioQuandoHouverInativosEDeOutroUsuario() {
			gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(descricao = "Aluguel", idPublico = ID_1), usuarioId)
			gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(descricao = "Academia", ativo = false, idPublico = ID_2), usuarioId)
			gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(descricao = "Streaming", idPublico = ID_3), outroUsuarioId)

			val gastos = gastoFixoRepository.listarAtivos(usuarioId)

			assertThat(gastos).extracting<String> { it.descricao }.containsExactly("Aluguel")
		}
	}

	@Nested
	inner class BuscarPorIdPublicoEUsuario {

		@Test
		fun deveRetornarNuloQuandoGastoFixoForDeOutroUsuario() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(), outroUsuarioId)

			val encontrado = gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)

			assertThat(encontrado).isNull()
		}
	}

	@Nested
	inner class Atualizar {

		@Test
		fun deveGravarOsNovosValores() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(), usuarioId)

			gastoFixoRepository.atualizar(criado.copy(descricao = "Aluguel novo", valorPadrao = Dinheiro("1600.00")), usuarioId)

			val lido = gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)!!
			assertThat(lido.descricao).isEqualTo("Aluguel novo")
			assertThat(lido.valorPadrao).isEqualByComparingTo(Dinheiro("1600.00"))
		}

		@Test
		fun deveNaoAlterarQuandoGastoFixoForDeOutroUsuario() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(descricao = "Aluguel"), outroUsuarioId)

			gastoFixoRepository.atualizar(criado.copy(descricao = "Invadido"), usuarioId)

			assertThat(gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, outroUsuarioId)!!.descricao).isEqualTo("Aluguel")
		}
	}

	@Nested
	inner class Desativar {

		@Test
		fun deveDesativarERetornarVerdadeiroQuandoGastoFixoForDoUsuario() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(), usuarioId)

			val desativado = gastoFixoRepository.desativar(criado.idPublico, usuarioId)

			assertThat(desativado).isTrue()
			assertThat(gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, usuarioId)!!.ativo).isFalse()
		}

		@Test
		fun deveRetornarFalsoSemDesativarQuandoGastoFixoForDeOutroUsuario() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(), outroUsuarioId)

			val desativado = gastoFixoRepository.desativar(criado.idPublico, usuarioId)

			assertThat(desativado).isFalse()
			assertThat(gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, outroUsuarioId)!!.ativo).isTrue()
		}
	}

	private companion object {
		val ID_1: UUID = UUID.fromString("00000000-0000-0000-0000-000000000041")
		val ID_2: UUID = UUID.fromString("00000000-0000-0000-0000-000000000042")
		val ID_3: UUID = UUID.fromString("00000000-0000-0000-0000-000000000043")
	}
}
