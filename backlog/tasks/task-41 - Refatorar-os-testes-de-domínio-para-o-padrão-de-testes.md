---
id: TASK-41
title: Refatorar os testes de domínio para o padrão de testes
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:26Z'
updated_date: '2026-12-12T17:44:55Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
priority: medium
type: chore
ordinal: 41000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Os testes de domínio (`Dinheiro`, `DistribuicaoSobras`, `Sumario`, `Lancamento`, `GastoFixo`, `Mes`) já são unitários, mas fogem do padrão da skill `escrever-testes`. Os nomes não seguem um formato, os comentários `// AC #n` ligam o teste a uma task em vez de descrever o comportamento, e laços `for` percorrem cenários no lugar de testes parametrizados, então uma falha não diz qual cenário quebrou. Além disso, os parâmetros de cálculo são montados de novo em cada arquivo. As TASK-28, TASK-31 e TASK-32 mudam regras do domínio: se alguma estiver em andamento, combine a ordem com o usuário para evitar conflito.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Há uma classe de teste por classe de domínio, com o mesmo nome (por exemplo, `MesValidacaoTest` vira `MesTest`)
- [x] #2 Os testes seguem o formato `deve<Resultado>Quando<Condicao>` e são agrupados por método com `@Nested`
- [x] #3 Os cenários em laço viram `@ParameterizedTest`, e cada cenário aparece com nome próprio no relatório
- [x] #4 Nenhum teste tem comentário que referencia critérios de aceite de tasks
- [x] #5 Parâmetros de cálculo e lançamentos vêm das fixtures compartilhadas
- [x] #6 Os exemplos numéricos do documento do projeto (restante 1.193,08 e 7.872,34) continuam como casos de teste explícitos
- [x] #7 A cobertura de linhas do pacote domain não cai
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Padrão em todos os testes de domain/: @Nested por método público, nomes deve<Resultado>Quando<Condicao>, sem crases e sem // AC, só AssertJ, @ParameterizedTest com name.
2. MesValidacaoTest vira MesTest (git mv).
3. DinheiroTest: Nested por método; casos repetidos viram @CsvSource/@ValueSource.
4. DistribuicaoSobrasTest: Nested Calcular; exemplos 1.193,08 e 7.872,34 explícitos; laços viram @MethodSource (JvmStatic no companion da classe externa) e @CsvSource; parâmetros via ParametrosCalculoFixture.
5. SumarioTest, LancamentoTest, GastoFixoTest e ParametrosCalculoTest usam LancamentoFixture, GastoFixoFixture, RelogioFixture e ParametrosCalculoFixture.
6. Remover testes que testam o Kotlin (toString/copy, sealed when) ou repetem outro teste (déficit não negativo, categorias zeradas).
7. Verificar: testes de domínio, cobertura JaCoCo do pacote domain contra a base (134 linhas cobertas), suíte completa.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Cobertura medida com JaCoCo rodando só os testes de domínio (./gradlew :server:test --tests 'br.dev.brunorsch.ledger.server.domain.*' :server:jacocoTestReport): 134 linhas cobertas e 12 perdidas antes e depois, igual em cada classe (as 12 perdidas são do Mes, usado só por outras camadas, e do enum TipoLancamento). Na primeira rodada GastoFixo e Lancamento.Receita perderam 1 linha, porque as fixtures sempre passam idPublico e o UUID gerado por padrão deixou de ser exercitado; entraram testes de Construtor que provam que o idPublico é gerado na criação (e que o gasto fixo nasce ativo). Esses testes usam o construtor direto de propósito, já que o que está sendo testado são os valores padrão.
Removidos por testarem recursos do Kotlin ou repetirem outro teste: toString/copy/equals e when exaustivo sobre Lancamento (estavam no SumarioTest), déficit não negativo e categorias zeradas iguais a ZERO (DistribuicaoSobrasTest).
Os laços de DistribuicaoSobrasTest usam @MethodSource apontando para funções @JvmStatic no companion da classe externa, porque uma inner class não tem companion. 70 cenários no Calcular.
Ambiente: neste Mac o java não está no PATH e o Docker é o OrbStack sem /var/run/docker.sock. Comandos rodados com JAVA_HOME=/opt/homebrew/Cellar/openjdk@25/25.0.5.1/libexec/openjdk.jdk/Contents/Home, DOCKER_HOST=unix:///Users/brunorsch/.orbstack/run/docker.sock e TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock; nada disso foi gravado no projeto.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Os testes de domínio seguem o padrão da skill escrever-testes. MesValidacaoTest virou MesTest; todas as classes têm @Nested por método público e nomes deve<Resultado>Quando<Condicao>, sem crases, sem comentários // AC e só com AssertJ. Os laços viraram @ParameterizedTest com name (CsvSource, ValueSource e MethodSource), e cada cenário aparece com nome próprio no relatório. Parâmetros de cálculo, lançamentos, gasto fixo e o instante atual vêm de ParametrosCalculoFixture, LancamentoFixture, GastoFixoFixture e RelogioFixture. Os exemplos 1.193,08 e 7.872,34 continuam como testes explícitos. Foram removidos quatro testes que testavam o Kotlin ou repetiam outro, e entraram testes de construtor para manter a cobertura de linhas do pacote domain (134 linhas, igual à base). Nenhum código de produção mudou. Verificado com ./gradlew :server:test --tests 'br.dev.brunorsch.ledger.server.domain.*' :server:jacocoTestReport e com ./gradlew :server:test completo (390 testes, 0 falhas).
<!-- SECTION:FINAL_SUMMARY:END -->
