---
id: TASK-29
title: Validar parâmetros de cálculo na criação do mês
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T00:43:53Z'
labels:
  - bug
  - backend
dependencies: []
references:
  - >-
    server/src/main/kotlin/br/dev/brunorsch/ledger/server/domain/ParametrosCalculo.kt
priority: high
type: bug
ordinal: 29000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A API aceita qualquer `parametrosCalculo` ao criar um mês. Um percentual negativo, um percentual acima de 100% ou essenciais e lazer somando mais de 100% são gravados no snapshot e fazem o GET do sumário do mês responder 500. Como o snapshot não pode ser alterado depois da criação, o mês fica quebrado para sempre. O front valida esses campos, mas é a API que protege o snapshot.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Criar mês com percentual de essenciais ou de lazer negativo ou acima de 100% (acima de 1 na API) retorna 400 com mensagem que identifica o campo
- [x] #2 Criar mês com essenciais + lazer acima de 100% retorna 400
- [x] #3 Criar mês com teto negativo retorna 400
- [x] #4 Nenhum mês é gravado quando a validação falha
- [x] #5 Valores nos limites continuam aceitos: percentual 0% e 100%, soma exatamente 100% e teto zero
- [x] #6 Testes unitários cobrem as regras, e um teste de integração da API cobre a rejeição com 400
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. ParametrosCalculo.validar(): percentuais entre 0 e 1 e soma até 1, com mensagem que nomeia o campo. 2. MesService.criar chama a validação antes de gravar, convertendo para ValidacaoException (400). 3. Teto negativo já é barrado pelo Dinheiro na desserialização (400). 4. ParametrosCalculoTest (unitário) e casos de 400 em MesApiTest.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Teto negativo é rejeitado na desserialização (Dinheiro não aceita negativo), e o handler devolve 400 com "Requisição inválida", sem nomear o campo; o AC #3 pede só o 400. Testes novos seguem o padrão de nomes escolhido pelo usuário (camelCase deve...Quando...).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Criar mês passou a validar os parâmetros de cálculo antes de gravar: ParametrosCalculo.validar() rejeita percentual fora de 0 a 1, nomeando o campo, e essenciais + lazer acima de 1. MesService.criar converte a falha em 400. Teto negativo continua barrado pelo Dinheiro na leitura do JSON (400). Limites aceitos: 0%, 100%, soma exatamente 100% e teto zero. Testes: ParametrosCalculoTest (12 casos) e três casos em MesApiTest, que conferem o 400 e que o mês não foi gravado. Verificado com ./gradlew :server:test: 160 testes, 0 falhas.
<!-- SECTION:FINAL_SUMMARY:END -->
