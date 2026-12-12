package br.dev.brunorsch.ledger.server.suporte

import br.dev.brunorsch.ledger.server.config.SegurancaConfig
import br.dev.brunorsch.ledger.server.fixture.MesFixture
import br.dev.brunorsch.ledger.server.service.UsuarioAutenticadoService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import tools.jackson.databind.json.JsonMapper

/**
 * Base dos testes de fatia `@WebMvcTest`: carrega a cadeia de segurança com o
 * decoder JWT de teste e resolve todo token para [MesFixture.USUARIO_ID]. O
 * `UsuarioAutenticadoService` é mockado aqui porque o `ApiExceptionHandler`
 * também depende dele.
 */
@Import(SegurancaConfig::class, SegurancaTesteConfig::class)
abstract class SuporteControllerTest {

	@Autowired
	lateinit var mockMvc: MockMvc

	@Autowired
	lateinit var jsonMapper: JsonMapper

	@MockkBean
	lateinit var usuarioAutenticadoService: UsuarioAutenticadoService

	@BeforeEach
	fun resolverUsuarioAutenticado() {
		every { usuarioAutenticadoService.resolver(any()) } returns MesFixture.USUARIO_ID
	}

	fun json(corpo: Any): String = jsonMapper.writeValueAsString(corpo)
}
