---
id: TASK-34
title: Remover o campo deficit sem uso do mês
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T01:03:24Z'
labels:
  - backend
  - frontend
dependencies: []
references:
  - server/src/main/kotlin/br/dev/brunorsch/ledger/server/dto/MesResponse.kt
priority: low
type: bug
ordinal: 34000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A tabela `meses` tem a coluna `deficit`, e o `MesResponse` a expõe, mas o `MesService` sempre grava zero e nenhum fluxo a atualiza. O déficit real é calculado na distribuição das sobras e já vem no sumário, que é o que o front exibe. Um campo fixo em zero no mês engana quem consome a API e pode acabar sendo usado no lugar do valor calculado. Os requisitos não preveem déficit persistido.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 A resposta da API do mês não tem mais o campo deficit, e o déficit continua disponível na distribuição do sumário
- [x] #2 A coluna deficit da tabela meses é removida por nova migração
- [x] #3 O tipo do mês no front não declara mais deficit, e o front continua exibindo o déficit do sumário
- [x] #4 Os testes de integração da API do mês passam sem o campo
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Migração V12 remove meses.deficit. 2. Remover deficit de Mes, MesService e MesResponse. 3. Os conversores Dinheiro ↔ BigDecimal do Spring Data JDBC ficaram sem uso (o deficit era a única coluna Dinheiro mapeada por entidade) e saem do JdbcConfig. 4. Front: tirar deficit de MesResponse em types.ts; o BlocoDistribuicao continua usando o déficit do sumário. 5. Testes: MesApiTest confere que o campo não existe; MigracoesPostgresTest confere que a coluna não existe.
<!-- SECTION:PLAN:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
O campo deficit do mês saiu: a migração V12 remove a coluna, e Mes, MesService e MesResponse deixam de declará-lo. Também saíram do JdbcConfig os conversores Dinheiro ↔ BigDecimal do Spring Data JDBC, que só existiam para essa coluna; os repositórios com SQL manual não os usam. No front, MesResponse não declara mais deficit, e o déficit exibido continua vindo da distribuição do sumário (BlocoDistribuicao). Testes: MesApiTest confere que a resposta não tem o campo, e MigracoesPostgresTest confere que a coluna não existe. Verificado com pnpm --dir web lint, pnpm --dir web exec tsc -b e ./gradlew :server:test (173 testes, 0 falhas).
<!-- SECTION:FINAL_SUMMARY:END -->
