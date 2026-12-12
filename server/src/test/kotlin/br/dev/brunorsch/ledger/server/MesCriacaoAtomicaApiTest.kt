package br.dev.brunorsch.ledger.server

import br.dev.brunorsch.ledger.server.suporte.SuportePostgres
import br.dev.brunorsch.ledger.server.suporte.comAutorizacao
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

/**
 * Sem `@Transactional` de propósito: a transação da criação do mês precisa
 * confirmar ou desfazer de verdade, e duas requisições concorrentes precisam
 * de conexões separadas. Por isso os dados são apagados a cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MesCriacaoAtomicaApiTest : SuportePostgres() {

	@Autowired
	lateinit var mockMvc: MockMvc

	@Autowired
	lateinit var jdbcTemplate: JdbcTemplate

	@BeforeEach
	fun registrarUsuario() {
		mockMvc.get("/api/v1/meses/ultimo") { comAutorizacao(UID) }
	}

	@AfterEach
	fun limpar() {
		jdbcTemplate.execute("DROP TRIGGER IF EXISTS tg_falhar_lancamento ON lancamentos")
		jdbcTemplate.execute("DROP FUNCTION IF EXISTS falhar_lancamento()")
		listOf("lancamentos", "gastos_fixos", "meses").forEach { tabela ->
			jdbcTemplate.update(
				"DELETE FROM $tabela WHERE usuario_id = (SELECT id FROM usuarios WHERE sujeito_provedor = ?)",
				UID,
			)
		}
	}

	@Test
	fun deveCriarUmUnicoMesQuandoDuasRequisicoesChegaremAoMesmoTempo() {
		val largada = CountDownLatch(1)
		val executor = Executors.newFixedThreadPool(2)
		val respostas = List(2) {
			executor.submit<Int> {
				largada.await()
				postarMes()
			}
		}

		largada.countDown()
		val status = respostas.map { it.get(30, TimeUnit.SECONDS) }
		executor.shutdown()

		assertThat(status).containsExactlyInAnyOrder(201, 409)
		assertThat(contar("meses")).isEqualTo(1)
	}

	@Test
	fun deveNaoGravarMesNemLancamentosQuandoGeracaoDosGastosFixosFalhar() {
		criarGastoFixo("aluguel")
		criarGastoFixo("falha")
		criarGatilhoQueFalhaNoLancamento("falha")

		val status = postarMes()

		assertThat(status).isEqualTo(500)
		assertThat(contar("meses")).isZero()
		assertThat(contar("lancamentos")).isZero()
	}

	private fun postarMes(): Int =
		mockMvc.post("/api/v1/meses") {
			comAutorizacao(UID)
			contentType = MediaType.APPLICATION_JSON
			content = """
				{
					"mesReferencia": "2026-10-01",
					"parametrosCalculo": {
						"versaoEsquema": 1,
						"percentuais": { "essenciais": 0.50, "lazer": 0.30 },
						"tetos": { "essenciais": "1300.00", "lazer": "700.00" }
					}
				}
			""".trimIndent()
		}.andReturn().response.status

	private fun criarGastoFixo(descricao: String) {
		mockMvc.post("/api/v1/gastos-fixos") {
			comAutorizacao(UID)
			contentType = MediaType.APPLICATION_JSON
			content = """{"descricao": "$descricao", "valorPadrao": "100.00"}"""
		}
			.andExpect { status { isCreated() } }
	}

	private fun criarGatilhoQueFalhaNoLancamento(descricao: String) {
		jdbcTemplate.execute(
			"""
			CREATE FUNCTION falhar_lancamento() RETURNS trigger AS $$
			BEGIN
				IF NEW.descricao = '$descricao' THEN
					RAISE EXCEPTION 'falha simulada na geração dos lançamentos';
				END IF;
				RETURN NEW;
			END;
			$$ LANGUAGE plpgsql
			""".trimIndent(),
		)
		jdbcTemplate.execute(
			"CREATE TRIGGER tg_falhar_lancamento BEFORE INSERT ON lancamentos FOR EACH ROW EXECUTE FUNCTION falhar_lancamento()",
		)
	}

	private fun contar(tabela: String): Int =
		jdbcTemplate.queryForObject(
			"SELECT count(*) FROM $tabela WHERE usuario_id = (SELECT id FROM usuarios WHERE sujeito_provedor = ?)",
			Int::class.java,
			UID,
		)!!

	companion object {
		private const val UID = "teste-criacao-atomica"
	}
}
