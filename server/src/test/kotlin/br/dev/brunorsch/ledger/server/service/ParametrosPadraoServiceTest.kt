package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.repository.ParametrosPadraoRepository
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class ParametrosPadraoServiceTest {

	private val parametrosPadraoRepository = mockk<ParametrosPadraoRepository>()
	private val parametrosPadraoService = ParametrosPadraoService(parametrosPadraoRepository)

	private val configurados = ParametrosCalculoFixture.parametrosCalculo(
		percentualEssenciais = BigDecimal("0.40"),
		percentualLazer = BigDecimal("0.20"),
		tetoEssenciais = Dinheiro("900.00"),
		tetoLazer = Dinheiro("400.00"),
	)

	@Nested
	inner class Obter {

		@Test
		fun deveRetornarOsParametrosDoDocumentoQuandoNaoHouverConfiguracaoSalva() {
			every { parametrosPadraoRepository.buscar(USUARIO_ID) } returns null

			val parametros = parametrosPadraoService.obter(USUARIO_ID)

			assertThat(parametros).isEqualTo(ParametrosCalculo.PADRAO)
		}

		@Test
		fun deveRetornarOsParametrosSalvosQuandoHouverConfiguracao() {
			every { parametrosPadraoRepository.buscar(USUARIO_ID) } returns configurados

			val parametros = parametrosPadraoService.obter(USUARIO_ID)

			assertThat(parametros).isEqualTo(configurados)
		}
	}

	@Nested
	inner class Alterar {

		@Test
		fun deveSalvarERetornarOsParametrosQuandoForemValidos() {
			every { parametrosPadraoRepository.salvar(USUARIO_ID, configurados) } just Runs

			val alterados = parametrosPadraoService.alterar(USUARIO_ID, configurados)

			assertThat(alterados).isEqualTo(configurados)
			verify(exactly = 1) { parametrosPadraoRepository.salvar(USUARIO_ID, configurados) }
		}

		@Test
		fun deveLancarValidacaoSemSalvarQuandoParametrosForemInvalidos() {
			val invalidos = ParametrosCalculoFixture.parametrosCalculo(
				percentualEssenciais = BigDecimal("0.70"),
				percentualLazer = BigDecimal("0.31"),
			)

			assertThatThrownBy { parametrosPadraoService.alterar(USUARIO_ID, invalidos) }
				.isInstanceOf(ValidacaoException::class.java)
				.hasMessageContaining("soma")
			verify(exactly = 0) { parametrosPadraoRepository.salvar(any(), any()) }
		}
	}

	private companion object {
		const val USUARIO_ID = MesFixture.USUARIO_ID
	}
}
