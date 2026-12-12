---
id: TASK-42
title: Enxugar os testes de integração da API
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:27Z'
updated_date: '2026-12-12T18:02:38Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-38
  - TASK-39
  - TASK-40
priority: medium
type: chore
ordinal: 42000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
São cerca de dez arquivos `*ApiTest` (umas 2.200 linhas), todos no pacote raiz, e cada um sobe o contexto completo com banco real. Depois das TASK-38, TASK-39 e TASK-40, boa parte dos cenários deles fica coberta nas camadas de baixo e passa a ser redundante: só deixa a suíte lenta e duplica JSON e helpers. A integração ponta a ponta deve ficar com o que só se verifica com tudo junto.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Por endpoint, a integração ponta a ponta mantém o caminho feliz e o isolamento entre usuários
- [x] #2 Os cenários já cobertos por teste de service, controller ou repositório saem da integração
- [x] #3 Continuam os testes que só fazem sentido ponta a ponta: migrações, segurança com token, empacotamento do front, health check e geração dos lançamentos de gastos fixos na criação do mês
- [x] #4 Nenhum JSON de request ou helper de criação fica duplicado entre classes
- [x] #5 Os testes ficam em pacotes que espelham o código de produção
- [x] #6 O tempo de `./gradlew :server:test` antes e depois fica registrado nas notas da task
- [x] #7 Cada critério verificável do documento do projeto continua coberto por pelo menos um teste
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Base suporte/SuporteApiTest (@SpringBootTest + MockMvc, helpers criarMes/criarGastoFixo/criarLancamento sobre as fixtures). 2. Integração dos recursos em controller/ (MesApiTest, MesCriacaoAtomicaApiTest, LancamentoApiTest, GastoFixoApiTest, SessaoApiTest, PingApiTest) com @Nested por endpoint: caminho feliz e isolamento entre usuários, mais geração de gastos fixos na criação do mês e snapshot por mês. 3. Infraestrutura no pacote da classe de produção: config/SegurancaApiTest, config/AutenticacaoLocalApiTest, config/EmpacotamentoWebTest, exception/ErroInternoApiTest; raiz fica com MigracoesPostgresTest, PrimeiroLoginApiTest e HealthCheck*. 4. Remover MesAlternanciasApiTest, MesSumarioApiTest, MesCriacaoGastosFixosApiTest, SessaoSemCredencialApiTest e LedgerApplicationTests e os cenários de erro já cobertos embaixo. 5. Atualizar a skill escrever-testes. 6. Medir ./gradlew :server:test antes e depois e registrar, com a tabela de cobertura dos critérios verificáveis.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Antes: ./gradlew :server:test --rerun levou 45,8 s, 45,5 s e 44,0 s (média ~45 s), 390 testes, 0 falhas. Neste Mac o Docker é o OrbStack: o Testcontainers precisa de DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock e TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock, e o JAVA_HOME do openjdk@25 do Homebrew.

Depois: ./gradlew :server:test --rerun levou 45,0 s, 37,0 s e 36,4 s (média ~39 s; ~37 s sem a primeira rodada), 353 testes, 0 falhas. Antes era ~45 s com 390 testes. As classes de integração caíram de 19 para 15, com cerca de 1.300 linhas a menos.

Cobertura dos critérios verificáveis do documento do projeto:
- Parâmetros de um mês não alteram outro mês: MesApiTest.ObterSumario (snapshot por mês) e DistribuicaoSobrasTest.deveUsarOsPercentuaisETetosDoSnapshotInformado.
- Gasto fixo novo ou alterado não muda meses já criados: MesApiTest.Criar (deveManterADespesaGeradaQuandoGastoFixoForAlteradoDepois, deveNaoGerarDespesaQuandoGastoFixoForCriadoDepoisDoMes).
- Editar lançamento não altera outro mês: LancamentoApiTest.Alterar.deveMudarOSumarioDoProprioMesSemAlterarOutroMesQuandoValorForEditado.
- essenciais + lazer + reservas = restante: DistribuicaoSobrasTest.deveFecharASomaDasCategoriasNoRestante.
- O sumário muda quando um lançamento é criado, editado, pago ou removido: SumarioTest (recalcular adicionado/removido, despesa paga) e LancamentoApiTest.Alterar.
- Um usuário não lê nem altera dados de outro: um teste de isolamento por endpoint nas classes *ApiTest de controller/ e nos testes de repositório.
- Exemplos numéricos da distribuição: DistribuicaoSobrasTest.deveDistribuirOExemploDoDocumento*.

Decisões: a integração ponta a ponta fica no pacote da classe de produção (controller/, config/, exception/); só migrações, primeiro login e health check ficam na raiz. Saíram MesAlternanciasApiTest, MesSumarioApiTest, MesCriacaoGastosFixosApiTest (o que fica foi para o MesApiTest), SessaoSemCredencialApiTest (503 coberto por SessaoServiceTest e SessaoControllerTest) e LedgerApplicationTests (todo teste de integração já sobe o contexto). Ping, segurança e health passaram de RANDOM_PORT para MockMvc no contexto compartilhado. A geração do correlation id ganhou a classe config/CorrelationIdFilterApiTest. A skill escrever-testes foi atualizada com a nova localização e a base SuporteApiTest.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
A integração ponta a ponta agora cobre, por endpoint, só o caminho feliz e o isolamento entre usuários, mais o que só se verifica com tudo junto: migrações, segurança com token, perfil local, empacotamento do front, health check, log estruturado, criação atômica do mês e geração dos lançamentos de gastos fixos. Os cenários de erro e validação já cobertos por domínio, service, controller e repositório saíram. A nova base suporte/SuporteApiTest centraliza o contexto e os helpers criarMes, criarGastoFixo e criarLancamento, montados a partir das fixtures, e não sobrou JSON de mês nem helper duplicado. As classes foram para os pacotes da classe de produção (controller/, config/, exception/), e a skill escrever-testes foi atualizada. Verificado com ./gradlew :server:test --rerun: 353 testes, 0 falhas, em ~37–45 s, contra ~45 s antes com 390 testes. Os tempos e a tabela de cobertura dos critérios do documento estão nas notas. Risco: o 503 sem credencial do Firebase agora só é coberto nas camadas de service e controller.
<!-- SECTION:FINAL_SUMMARY:END -->
