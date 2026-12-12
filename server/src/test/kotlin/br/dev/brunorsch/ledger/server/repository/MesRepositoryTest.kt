package br.dev.brunorsch.ledger.server.repository

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.fixture.ParametrosCalculoFixture
import br.dev.brunorsch.ledger.server.fixture.RelogioFixture
import br.dev.brunorsch.ledger.server.suporte.SuporteRepositorioTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class MesRepositoryTest : SuporteRepositorioTest() {

	private var usuarioId = 0L
	private var outroUsuarioId = 0L

	@BeforeEach
	fun inserirUsuarios() {
		usuarioId = inserirUsuario("repositorio-mes-1")
		outroUsuarioId = inserirUsuario("repositorio-mes-2")
	}

	@Nested
	inner class Save {

		@Test
		fun devePreservarParametrosDeCalculoEmJsonbEOsDemaisCampos() {
			val parametros = ParametrosCalculoFixture.parametrosCalculo(
				versaoEsquema = 1,
				percentualEssenciais = BigDecimal("0.33"),
				percentualLazer = BigDecimal("0.27"),
				tetoEssenciais = Dinheiro("123456789012.34"),
				tetoLazer = Dinheiro("0.01"),
			)
			val salvo = mesRepository.save(
				MesFixture.mes(id = null, usuarioId = usuarioId, parametrosCalculo = parametros, alternarLazer = false),
			)

			val lido = mesRepository.findByIdPublicoAndUsuarioId(salvo.idPublico, usuarioId)!!

			assertThat(lido.parametrosCalculo.versaoEsquema).isEqualTo(1)
			assertThat(lido.parametrosCalculo.percentuais.essenciais).isEqualByComparingTo(BigDecimal("0.33"))
			assertThat(lido.parametrosCalculo.percentuais.lazer).isEqualByComparingTo(BigDecimal("0.27"))
			assertThat(lido.parametrosCalculo.tetos.essenciais).isEqualByComparingTo(Dinheiro("123456789012.34"))
			assertThat(lido.parametrosCalculo.tetos.lazer).isEqualByComparingTo(Dinheiro("0.01"))
			assertThat(lido.mesReferencia).isEqualTo(MesFixture.MES_REFERENCIA)
			assertThat(lido.alternarInvestir).isTrue()
			assertThat(lido.alternarLazer).isFalse()
			assertThat(lido.criadoEm).isEqualTo(RelogioFixture.AGORA)
		}
	}

	@Nested
	inner class FindByIdPublicoAndUsuarioId {

		@Test
		fun deveRetornarNuloQuandoMesForDeOutroUsuario() {
			val mes = inserirMes(outroUsuarioId)

			val encontrado = mesRepository.findByIdPublicoAndUsuarioId(mes.idPublico, usuarioId)

			assertThat(encontrado).isNull()
		}
	}

	@Nested
	inner class FindByMesReferenciaAndUsuarioId {

		@Test
		fun deveRetornarOMesDoUsuarioQuandoOutroUsuarioTiverAMesmaReferencia() {
			inserirMes(outroUsuarioId, idPublico = MES_1)
			val doUsuario = inserirMes(usuarioId, idPublico = MES_2)

			val encontrado = mesRepository.findByMesReferenciaAndUsuarioId(MesFixture.MES_REFERENCIA, usuarioId)

			assertThat(encontrado!!.idPublico).isEqualTo(doUsuario.idPublico)
		}

		@Test
		fun deveRetornarNuloQuandoSoOutroUsuarioTiverAReferencia() {
			inserirMes(outroUsuarioId)

			val encontrado = mesRepository.findByMesReferenciaAndUsuarioId(MesFixture.MES_REFERENCIA, usuarioId)

			assertThat(encontrado).isNull()
		}
	}

	@Nested
	inner class FindFirstByUsuarioIdOrderByMesReferenciaDesc {

		@Test
		fun deveRetornarOMesMaisRecenteDoUsuarioIgnorandoMesesDeOutroUsuario() {
			inserirMes(usuarioId, idPublico = MES_1, mesReferencia = LocalDate.of(2026, 9, 1))
			inserirMes(usuarioId, idPublico = MES_2, mesReferencia = LocalDate.of(2026, 10, 1))
			inserirMes(outroUsuarioId, idPublico = MES_3, mesReferencia = LocalDate.of(2026, 12, 1))

			val ultimo = mesRepository.findFirstByUsuarioIdOrderByMesReferenciaDesc(usuarioId)

			assertThat(ultimo!!.mesReferencia).isEqualTo(LocalDate.of(2026, 10, 1))
		}

		@Test
		fun deveRetornarNuloQuandoUsuarioNaoTiverMeses() {
			inserirMes(outroUsuarioId)

			val ultimo = mesRepository.findFirstByUsuarioIdOrderByMesReferenciaDesc(usuarioId)

			assertThat(ultimo).isNull()
		}
	}

	private companion object {
		val MES_1: UUID = UUID.fromString("00000000-0000-0000-0000-000000000061")
		val MES_2: UUID = UUID.fromString("00000000-0000-0000-0000-000000000062")
		val MES_3: UUID = UUID.fromString("00000000-0000-0000-0000-000000000063")
	}
}
