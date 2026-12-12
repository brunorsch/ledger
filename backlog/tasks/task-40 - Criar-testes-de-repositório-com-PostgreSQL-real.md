---
id: TASK-40
title: Criar testes de repositório com PostgreSQL real
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:16Z'
updated_date: '2026-12-12T17:23:06Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
references:
  - backlog/decisions
priority: medium
type: task
ordinal: 40000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
`LancamentoRepository` e `GastoFixoRepository` usam SQL manual (decision-3), e o `MesRepository` grava os parâmetros de cálculo em JSONB. Essas consultas só são cobertas indiretamente pelos testes de API: um join errado ou um filtro de `usuario_id` faltando só aparece como efeito na resposta HTTP. O AGENTS.md exige PostgreSQL real, porque `NUMERIC` e `JSONB` se comportam diferente num banco em memória.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Cada repositório tem sua classe de teste com PostgreSQL via Testcontainers, sem subir a camada web
- [x] #2 Cada consulta tem teste garantindo que dados de outro usuário não voltam
- [x] #3 Gravar e ler parâmetros de cálculo em JSONB e valores em NUMERIC(14,2) preserva os valores
- [x] #4 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Base suporte/SuporteRepositorioTest: @DataJdbcTest com Replace.NONE sobre o SuportePostgres, Jackson importado (JdbcConfig grava JSONB), helpers inserirUsuario e inserirMes. 2. GastoFixoRepositoryTest, LancamentoRepositoryTest e MesRepositoryTest em repository/, com @Nested por método. 3. Cada consulta com teste de dados de outro usuário. 4. Gravar e ler NUMERIC(14,2) no limite (12 dígitos inteiros) e ParametrosCalculo em JSONB com percentuais e tetos não triviais. 5. Mutação de controle: sem o filtro usuario_id no DELETE, o teste de isolamento falha. 6. Skill escrever-testes com o exemplo usando a base.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Mutação de controle: com o filtro usuario_id trocado por uma condição sempre verdadeira no DELETE do LancamentoRepository, deveRetornarFalsoSemRemoverQuandoLancamentoForDeOutroUsuario falhou; o arquivo foi restaurado. Os ids públicos das fixtures são fixos e únicos no banco, então os testes que inserem várias linhas passam ids distintos.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Os três repositórios têm teste com PostgreSQL real via Testcontainers, sem a camada web: GastoFixoRepositoryTest, LancamentoRepositoryTest e MesRepositoryTest, sobre a nova base suporte/SuporteRepositorioTest (@DataJdbcTest). Cada consulta tem teste garantindo que dados de outro usuário não voltam nem são alterados ou removidos. Os testes também conferem que NUMERIC(14,2) preserva valores no limite e que os parâmetros de cálculo em JSONB voltam iguais. Uma mutação de controle (DELETE sem filtro de usuário) foi pega pelo teste de isolamento. A skill escrever-testes passou a usar a base no exemplo. Verificado com ./gradlew :server:test (322 testes, 0 falhas; 25 novos).
<!-- SECTION:FINAL_SUMMARY:END -->
