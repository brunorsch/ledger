package br.dev.brunorsch.ledger.server.suporte

import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.dto.CriarGastoFixoRequest
import br.dev.brunorsch.ledger.server.dto.CriarLancamentoRequest
import br.dev.brunorsch.ledger.server.dto.CriarMesRequest
import br.dev.brunorsch.ledger.server.fixture.GastoFixoFixture
import br.dev.brunorsch.ledger.server.fixture.LancamentoFixture
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import tools.jackson.databind.json.JsonMapper

/**
 * Base dos testes de integração ponta a ponta: contexto completo, token assinado
 * pelo [SegurancaTesteConfig] e PostgreSQL real. Os helpers criam os recursos pela
 * própria API e devolvem o id público. O `@Transactional` fica em cada classe,
 * porque há testes que precisam confirmar as transações de verdade.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class SuporteApiTest : SuportePostgres() {

	@Autowired
	lateinit var mockMvc: MockMvc

	@Autowired
	lateinit var jsonMapper: JsonMapper

	@Autowired
	lateinit var jdbcTemplate: JdbcTemplate

	fun json(corpo: Any): String = jsonMapper.writeValueAsString(corpo)

	fun criarMes(
		request: CriarMesRequest = MesFixture.criarRequest(),
		uid: String = TokenTestes.UID_PADRAO,
	): String = criar("/api/v1/meses", request, uid)

	fun criarGastoFixo(
		request: CriarGastoFixoRequest = GastoFixoFixture.criarRequest(),
		uid: String = TokenTestes.UID_PADRAO,
	): String = criar("/api/v1/gastos-fixos", request, uid)

	fun criarLancamento(
		mesId: String,
		request: CriarLancamentoRequest = LancamentoFixture.criarDespesaRequest(),
		uid: String = TokenTestes.UID_PADRAO,
	): String = criar("/api/v1/meses/$mesId/lancamentos", request, uid)

	fun alterarParametrosPadrao(
		parametros: ParametrosCalculo,
		uid: String = TokenTestes.UID_PADRAO,
	) {
		mockMvc.put("/api/v1/parametros-padrao") {
			comAutorizacao(uid)
			contentType = MediaType.APPLICATION_JSON
			content = json(parametros)
		}
			.andExpect { status { isOk() } }
	}

	private fun criar(uri: String, request: Any, uid: String): String {
		val resposta = mockMvc.post(uri) {
			comAutorizacao(uid)
			contentType = MediaType.APPLICATION_JSON
			content = json(request)
		}
			.andExpect { status { isCreated() } }
			.andReturn()

		return jsonMapper.readTree(resposta.response.contentAsString)["id"].stringValue()
	}
}
