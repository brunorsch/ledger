---
name: escrever-testes
description: Padrão de testes do backend do Ledger (Kotlin, Spring Boot 4, JUnit 5, MockK, Testcontainers). Diz qual tipo de teste escrever para cada camada, como nomear, como organizar com @Nested e como usar as fixtures. Use sempre que for criar, alterar ou revisar testes em server/src/test.
---

# Escrever testes do backend

Os testes seguem o padrão do repositório sicredi-sessao-votacao, com uma diferença
intencional: teste que precisa de banco usa PostgreSQL real (Testcontainers), nunca H2.

## Qual teste escrever

| O que está sendo testado | Tipo de teste | Sobe Spring? | Banco |
|---|---|---|---|
| Regra de domínio (`domain`): cálculo, validação, conversão | Unitário puro | Não | Não |
| Regra de service: orquestração, exceções, o que é salvo | Unitário com MockK | Não | Não |
| Controller: status, validação de entrada, JSON, mapeamento de erros, 401 | Fatia `@WebMvcTest` com `@MockkBean` | Só a camada web | Não |
| Repositório: SQL, filtro por `usuario_id`, `NUMERIC`, `JSONB` | `@DataJdbcTest` | Só a camada de dados | PostgreSQL real |
| Fluxo completo de um endpoint | Integração `@SpringBootTest` | Tudo | PostgreSQL real |

Teste cada regra na camada mais baixa onde ela mora:

- Validação de entrada, códigos de status e mensagens do `ApiExceptionHandler`: teste de controller.
- Regras dos services (mês duplicado, não encontrado, o que é gravado, datas): teste de service.
- Consultas e isolamento por `usuario_id` no SQL: teste de repositório.
- A integração ponta a ponta cobre só o **caminho feliz de cada endpoint** e o
  **isolamento entre usuários**, além do que só se verifica com tudo junto (migrações,
  segurança com token real, empacotamento do front, health check, geração dos
  lançamentos de gastos fixos na criação do mês). Não repita nela os cenários de erro
  já cobertos embaixo.

## Estrutura

- Uma classe de teste por classe de produção, com o mesmo nome mais `Test`, no mesmo
  pacote (`service/GastoFixoService.kt` → `service/GastoFixoServiceTest.kt`). A
  integração ponta a ponta também fica no pacote da classe de produção que ela
  exercita, com sufixo `ApiTest` (`controller/MesController.kt` →
  `controller/MesApiTest.kt`, `config/SegurancaConfig.kt` → `config/SegurancaApiTest.kt`).
  Só o que não tem classe de produção própria (migrações, health check) fica no pacote raiz.
- Um `@Nested inner class` por método público, com o nome do método em PascalCase
  (`criar` → `inner class Criar`).
- Nome do teste em camelCase no formato `deve<Resultado>Quando<Condicao>`:
  `deveLancarNaoEncontradoQuandoGastoFixoForDeOutroUsuario`. Sem crases e sem espaços.
  Se não houver condição relevante, use só `deve<Resultado>`.
- Arrange, act e assert separados por uma linha em branco, sem comentários.
- Sem comentários do tipo `// AC #n`: o nome do teste descreve o comportamento, não a task.
- Vários cenários da mesma regra viram `@ParameterizedTest` com `name`, nunca um laço
  `for` dentro do teste, para cada cenário aparecer com nome próprio no relatório.
- Dinheiro: compare com `isEqualByComparingTo` (AssertJ), nunca com `isEqualTo`.
- Asserções com AssertJ. Mocks com MockK; não use Mockito.

## Fixtures e suporte

- Fixtures ficam em `server/src/test/kotlin/br/dev/brunorsch/ledger/server/fixture/`,
  um `object` por tipo (`GastoFixoFixture`, `MesFixture`, `LancamentoFixture`,
  `ParametrosCalculoFixture`), com funções que criam o objeto de domínio e os requests.
- Cada parâmetro tem um valor padrão **fixo e realista** (nada aleatório). O teste
  sobrescreve por parâmetro nomeado só o que importa para ele, e assim o que importa
  fica visível no próprio teste:

  ```kotlin
  object GastoFixoFixture {

  	val ID_PUBLICO: UUID = UUID.fromString("00000000-0000-0000-0000-000000000004")

  	fun gastoFixo(
  		descricao: String = "Aluguel",
  		valorPadrao: Dinheiro = Dinheiro("1500.00"),
  		ativo: Boolean = true,
  		id: Long? = 4L,
  		idPublico: UUID = ID_PUBLICO,
  	) = GastoFixo(descricao, valorPadrao, ativo, id, idPublico)

  	fun criarRequest(
  		descricao: String = "Aluguel",
  		valorPadrao: Dinheiro = Dinheiro("1500.00"),
  	) = CriarGastoFixoRequest(descricao, valorPadrao)
  }
  ```

- Datas geradas pelo código vêm do bean `java.time.Clock` (`RelogioConfig`). No teste
  unitário, passe `RelogioFixture.relogio()` ao service e confira o valor exato contra
  `RelogioFixture.AGORA`; não compare com `Instant.now()`.
- Fixtures existentes: `ParametrosCalculoFixture` (50%/30%, tetos R$ 1.300 e R$ 700),
  `MesFixture` (outubro de 2026, usuário `MesFixture.USUARIO_ID`), `LancamentoFixture`
  (despesa, receita e seus requests), `GastoFixoFixture` e `RelogioFixture`.
- Suporte compartilhado fica em `server/src/test/kotlin/br/dev/brunorsch/ledger/server/suporte/`:
  `SuportePostgres` (container do PostgreSQL), `SegurancaTesteConfig` (decoder JWT de
  teste), `TokenTestes`, a extensão `comAutorizacao()` do MockMvc e as bases
  `SuporteControllerTest` (fatias `@WebMvcTest`), `SuporteRepositorioTest`
  (fatias `@DataJdbcTest`) e `SuporteApiTest` (integração ponta a ponta).
- No JSON de request: para o caso válido, serialize a fixture com o `JsonMapper`; para
  casos inválidos (campo ausente, valor malformado), escreva o JSON literal no teste,
  porque o defeito é o que está sendo testado.

## Exemplos

### Unitário de domínio

```kotlin
class GastoFixoTest {

	@Nested
	inner class ParaLancamento {

		@Test
		fun deveGerarDespesaNaoPagaDeOrigemGastoFixoComOValorPadrao() {
			val gastoFixo = GastoFixoFixture.gastoFixo(valorPadrao = Dinheiro("1500.00"))

			val despesa = gastoFixo.paraLancamento()

			assertThat(despesa.valor).isEqualByComparingTo(Dinheiro("1500.00"))
			assertThat(despesa.pago).isFalse()
			assertThat(despesa.origemGastoFixo).isTrue()
		}
	}
}
```

### Unitário de service com MockK

Mocke só os colaboradores do service. Verifique o que foi salvo com `slot` ou `verify`.
Prefira mocks estritos; use `relaxed = true` só quando o retorno não importa.

```kotlin
class GastoFixoServiceTest {

	private val gastoFixoRepository = mockk<GastoFixoRepository>()
	private val gastoFixoService = GastoFixoService(gastoFixoRepository)

	@Nested
	inner class Alterar {

		@Test
		fun deveManterOsCamposNaoInformadosQuandoAlterarSoOValor() {
			val atual = GastoFixoFixture.gastoFixo(descricao = "Aluguel", valorPadrao = Dinheiro("1500.00"))
			val salvo = slot<GastoFixo>()
			every { gastoFixoRepository.buscarPorIdPublicoEUsuario(atual.idPublico, 1L) } returns atual
			every { gastoFixoRepository.atualizar(capture(salvo), 1L) } just Runs

			gastoFixoService.alterar(atual.idPublico, 1L, AlterarGastoFixoRequest(valorPadrao = Dinheiro("1600.00")))

			assertThat(salvo.captured.descricao).isEqualTo("Aluguel")
			assertThat(salvo.captured.valorPadrao).isEqualByComparingTo(Dinheiro("1600.00"))
		}

		@Test
		fun deveLancarNaoEncontradoQuandoGastoFixoForDeOutroUsuario() {
			val id = UUID.fromString("00000000-0000-0000-0000-00000000000b")
			every { gastoFixoRepository.buscarPorIdPublicoEUsuario(id, 1L) } returns null

			assertThatThrownBy { gastoFixoService.alterar(id, 1L, AlterarGastoFixoRequest()) }
				.isInstanceOf(GastoFixoNaoEncontradoException::class.java)
		}
	}
}
```

### Fatia de controller com `@WebMvcTest`

Estenda `SuporteControllerTest` (pacote `suporte`). Ele importa `SegurancaConfig` e
`SegurancaTesteConfig` (a fatia não carrega classes `@Configuration` sozinha), injeta
`mockMvc` e `jsonMapper`, oferece `json(objeto)` e mocka o `UsuarioAutenticadoService`,
resolvendo todo token para `MesFixture.USUARIO_ID`. Na classe de teste, mocke só os
services do controller com `@MockkBean`. Casos de corpo inválido do mesmo endpoint
vão num `@ParameterizedTest` com `@ValueSource` de JSONs literais. Tratamentos
transversais do `ApiExceptionHandler` (500, rota inexistente, usuário não encontrado)
ficam no `ApiExceptionHandlerTest`.

```kotlin
@WebMvcTest(GastoFixoController::class)
class GastoFixoControllerTest : SuporteControllerTest() {

	@MockkBean
	lateinit var gastoFixoService: GastoFixoService

	@Nested
	inner class Criar {

		@Test
		fun deveRetornar201ComValorComoStringQuandoRequestForValido() {
			every { gastoFixoService.criar(MesFixture.USUARIO_ID, any()) } returns GastoFixoFixture.gastoFixo()

			mockMvc.post("/api/v1/gastos-fixos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"descricao":"Aluguel","valorPadrao":"1500.00"}"""
			}
				.andExpect { status { isCreated() } }
				.andExpect { jsonPath("$.valorPadrao") { value("1500.00") } }
		}

		@Test
		fun deveRetornar400SemChamarServiceQuandoValorPadraoForAusente() {
			mockMvc.post("/api/v1/gastos-fixos") {
				comAutorizacao()
				contentType = MediaType.APPLICATION_JSON
				content = """{"descricao":"Aluguel"}"""
			}
				.andExpect { status { isBadRequest() } }

			verify(exactly = 0) { gastoFixoService.criar(any(), any()) }
		}

		@Test
		fun deveRetornar401QuandoNaoHouverToken() {
			mockMvc.post("/api/v1/gastos-fixos") {
				contentType = MediaType.APPLICATION_JSON
				content = """{"descricao":"Aluguel","valorPadrao":"1500.00"}"""
			}
				.andExpect { status { isUnauthorized() } }
		}
	}

	@Nested
	inner class Remover {

		@Test
		fun deveRetornar404ComMensagemQuandoGastoFixoNaoForEncontrado() {
			val id = UUID.fromString("00000000-0000-0000-0000-00000000000b")
			every { gastoFixoService.remover(id, MesFixture.USUARIO_ID) } throws GastoFixoNaoEncontradoException()

			mockMvc.delete("/api/v1/gastos-fixos/$id") { comAutorizacao() }
				.andExpect { status { isNotFound() } }
				.andExpect { jsonPath("$.mensagem") { value("Gasto fixo não encontrado para o usuário atual") } }
		}
	}
}
```

### Repositório com `@DataJdbcTest`

Estenda `SuporteRepositorioTest` (pacote `suporte`). Ele usa o PostgreSQL do
`SuportePostgres` sem trocar por banco embutido, carrega o Jackson (o `JdbcConfig`
grava os parâmetros de cálculo em JSONB), injeta `jdbcTemplate` e `mesRepository` e
oferece `inserirUsuario(uid)` e `inserirMes(usuarioId)`. Cada teste roda numa
transação desfeita no fim. Importe só o repositório testado com `@Import`
(o `MesRepository`, do Spring Data, já vem na fatia). Toda consulta tem um teste com
dados de outro usuário. Quando inserir várias linhas, passe `idPublico` distintos,
porque o das fixtures é fixo e único no banco.

```kotlin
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
	inner class Desativar {

		@Test
		fun deveRetornarFalsoSemDesativarQuandoGastoFixoForDeOutroUsuario() {
			val criado = gastoFixoRepository.criar(GastoFixoFixture.gastoFixo(), outroUsuarioId)

			val desativado = gastoFixoRepository.desativar(criado.idPublico, usuarioId)

			assertThat(desativado).isFalse()
			assertThat(gastoFixoRepository.buscarPorIdPublicoEUsuario(criado.idPublico, outroUsuarioId)!!.ativo).isTrue()
		}
	}
}
```

### Integração ponta a ponta

Contexto completo, token assinado pelo `SegurancaTesteConfig` e banco real. Por
endpoint, só o caminho feliz e o isolamento entre usuários, num `@Nested` por método
do controller. Estenda `SuporteApiTest` (pacote `suporte`): ele injeta `mockMvc`,
`jsonMapper` e `jdbcTemplate` e oferece `json(objeto)`, `criarMes`, `criarGastoFixo`
e `criarLancamento`, que criam pela API a partir das fixtures (com `uid` opcional) e
devolvem o id público. Não escreva JSON de request nem helper de criação na classe.
Anote a classe com `@Transactional` para desfazer os dados no fim de cada teste; só
deixe sem quando o teste precisar confirmar transações de verdade (concorrência,
rollback), e então apague os dados no `@AfterEach`.

```kotlin
@Transactional
class GastoFixoApiTest : SuporteApiTest() {

	@Nested
	inner class Listar {

		@Test
		fun deveListarSoOsGastosFixosAtivos() {
			criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Aluguel"))
			val desativado = criarGastoFixo(GastoFixoFixture.criarRequest(descricao = "Academia"))
			mockMvc.delete("/api/v1/gastos-fixos/$desativado") { comAutorizacao() }

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao() }
				.andExpect { status { isOk() } }
				.andExpect { jsonPath("$.length()") { value(1) } }
				.andExpect { jsonPath("$[0].descricao") { value("Aluguel") } }
		}

		@Test
		fun deveNaoListarGastosFixosDeOutroUsuario() {
			criarGastoFixo(uid = TokenTestes.UID_OUTRO)

			mockMvc.get("/api/v1/gastos-fixos") { comAutorizacao() }
				.andExpect { jsonPath("$.length()") { value(0) } }
		}
	}
}
```

## Dependências

MockK (`io.mockk:mockk`), springmockk (`com.ninja-squad:springmockk`, para
`@MockkBean`) e `spring-boot-starter-security-oauth2-resource-server-test`: no Spring
Boot 4, sem esse starter a fatia `@WebMvcTest` não configura o Spring Security e o
contexto não sobe.

## Verificação

- Durante o ciclo: `./gradlew :server:test --tests '*NomeDaClasseTest'`.
- No fim: `./gradlew :server:test` completo (precisa do Docker).
