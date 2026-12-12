---
id: TASK-30
title: Garantir criação de mês única e atômica
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T00:47:57Z'
labels:
  - bug
  - backend
dependencies: []
references:
  - server/src/main/kotlin/br/dev/brunorsch/ledger/server/service/MesService.kt
priority: medium
type: bug
ordinal: 30000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
`MesService.criar` verifica se o mês já existe e só depois insere, e a tabela `meses` não tem restrição única em (usuario_id, mes_referencia). Duas requisições simultâneas (duplo clique, retry de rede) podem criar o mesmo mês duas vezes, e a partir daí a busca por referência fica ambígua. A criação também não roda em transação. Se a geração dos lançamentos a partir dos gastos fixos falhar, o mês fica gravado sem eles, e a nova tentativa responde que o mês já existe. Se o banco de produção já tiver meses duplicados, a restrição única não será aplicável sem tratá-los antes.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 O banco impede dois meses com a mesma referência para o mesmo usuário
- [x] #2 Criar um mês que já existe retorna 409, inclusive quando duas requisições chegam ao mesmo tempo
- [x] #3 Se a geração dos lançamentos a partir dos gastos fixos falhar, nem o mês nem nenhum lançamento é gravado
- [x] #4 Testes de integração com Testcontainers cobrem a duplicata e o rollback
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Migração V11 com restrição única (usuario_id, mes_referencia); se houver duplicatas, a migração falha sem alterar nada. 2. MesService.criar com @Transactional, sem a consulta prévia: a DuplicateKeyException do insert vira MesJaExisteException (409). 3. MesCriacaoAtomicaApiTest sem @Transactional: duas requisições simultâneas (201 e 409, um único mês) e falha simulada por gatilho na geração dos lançamentos (nada gravado).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Conferi que o teste de rollback é significativo: sem o @Transactional em MesService.criar, MesCriacaoAtomicaApiTest falha. A falha da geração é simulada com um gatilho do Postgres que rejeita o insert de um lançamento, removido no @AfterEach. A V11 não trata duplicatas que já existam: se houver alguma num banco existente, o Flyway para nessa migração e elas precisam ser resolvidas à mão.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
A criação de mês ficou única e atômica. A migração V11 adiciona a restrição única (usuario_id, mes_referencia). MesService.criar roda em transação e traduz a violação de unicidade em 409, o que cobre também duas requisições simultâneas; a consulta prévia de existência saiu. Se a geração dos lançamentos dos gastos fixos falhar, nem o mês nem os lançamentos ficam gravados. Testes: MesCriacaoAtomicaApiTest (concorrência e rollback, com PostgreSQL real), e o 409 de MesCriacaoGastosFixosApiTest continua passando. Verificado com ./gradlew :server:test: 162 testes, 0 falhas. Risco: num banco que já tenha meses duplicados, a V11 falha até as duplicatas serem resolvidas.
<!-- SECTION:FINAL_SUMMARY:END -->
