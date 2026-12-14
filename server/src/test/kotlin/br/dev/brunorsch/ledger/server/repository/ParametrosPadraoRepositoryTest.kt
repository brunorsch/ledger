package br.dev.brunorsch.ledger.server.repository

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteRepositorioTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import java.math.BigDecimal

@Import(ParametrosPadraoRepository::class)
class ParametrosPadraoRepositoryTest : SuporteRepositorioTest() {

	@Autowired
	lateinit var parametrosPadraoRepository: ParametrosPadraoRepository

	private var usuarioId = 0L
	private var outroUsuarioId = 0L

	private val configurados = ParametrosCalculoFixture.parametrosCalculo(
		percentualEssenciais = BigDecimal("0.40"),
		percentualLazer = BigDecimal("0.20"),
		tetoEssenciais = Dinheiro("123456789012.34"),
		tetoLazer = Dinheiro("400.00"),
	)

	@BeforeEach
	fun inserirUsuarios() {
		usuarioId = inserirUsuario("repositorio-parametros-padrao-1")
		outroUsuarioId = inserirUsuario("repositorio-parametros-padrao-2")
	}

	@Nested
	inner class Buscar {

		@Test
		fun deveRetornarNuloQuandoUsuarioNaoTiverConfiguracao() {
			val parametros = parametrosPadraoRepository.buscar(usuarioId)

			assertThat(parametros).isNull()
		}

		@Test
		fun deveRetornarNuloQuandoSoOutroUsuarioTiverConfiguracao() {
			parametrosPadraoRepository.salvar(outroUsuarioId, configurados)

			val parametros = parametrosPadraoRepository.buscar(usuarioId)

			assertThat(parametros).isNull()
		}
	}

	@Nested
	inner class Salvar {

		@Test
		fun deveGravarEmJsonbPreservandoPercentuaisETetos() {
			parametrosPadraoRepository.salvar(usuarioId, configurados)

			val lidos = parametrosPadraoRepository.buscar(usuarioId)!!
			assertThat(lidos.versaoEsquema).isEqualTo(1)
			assertThat(lidos.percentuais.essenciais).isEqualByComparingTo(BigDecimal("0.40"))
			assertThat(lidos.percentuais.lazer).isEqualByComparingTo(BigDecimal("0.20"))
			assertThat(lidos.tetos.essenciais).isEqualByComparingTo(Dinheiro("123456789012.34"))
			assertThat(lidos.tetos.lazer).isEqualByComparingTo(Dinheiro("400.00"))
		}

		@Test
		fun deveAtualizarAMesmaLinhaQuandoUsuarioJaTiverConfiguracao() {
			parametrosPadraoRepository.salvar(usuarioId, ParametrosCalculoFixture.parametrosCalculo())

			parametrosPadraoRepository.salvar(usuarioId, configurados)

			val linhas = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM parametros_padrao WHERE usuario_id = ?",
				Long::class.java,
				usuarioId,
			)
			assertThat(linhas).isEqualTo(1L)
			assertThat(parametrosPadraoRepository.buscar(usuarioId)).isEqualTo(configurados)
		}

		@Test
		fun deveNaoAlterarAConfiguracaoDeOutroUsuario() {
			parametrosPadraoRepository.salvar(outroUsuarioId, ParametrosCalculoFixture.parametrosCalculo())

			parametrosPadraoRepository.salvar(usuarioId, configurados)

			assertThat(parametrosPadraoRepository.buscar(outroUsuarioId)).isEqualTo(ParametrosCalculoFixture.parametrosCalculo())
		}
	}
}
