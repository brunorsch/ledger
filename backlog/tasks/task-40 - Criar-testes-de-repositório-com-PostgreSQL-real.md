---
id: TASK-40
title: Criar testes de repositório com PostgreSQL real
status: To Do
assignee: []
created_date: '2026-12-12T00:22:16Z'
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
- [ ] #1 Cada repositório tem sua classe de teste com PostgreSQL via Testcontainers, sem subir a camada web
- [ ] #2 Cada consulta tem teste garantindo que dados de outro usuário não voltam
- [ ] #3 Gravar e ler parâmetros de cálculo em JSONB e valores em NUMERIC(14,2) preserva os valores
- [ ] #4 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->
