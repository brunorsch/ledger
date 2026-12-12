---
id: TASK-39
title: Criar testes de controller com @WebMvcTest
status: To Do
assignee: []
created_date: '2026-12-12T00:22:16Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
priority: medium
type: task
ordinal: 39000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje validação de entrada, códigos de status, mapeamento de exceções pelo `ApiExceptionHandler` e serialização de `Dinheiro` como string só são testados ponta a ponta. Como no `PautaControllerTest` do sicredi-sessao-votacao, esses cenários cabem em testes de fatia, rápidos e sem banco, com os services mockados.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Cada controller tem sua classe de teste `@WebMvcTest`, com os services mockados por `@MockkBean`
- [ ] #2 Cada campo obrigatório ou validado dos requests tem teste de 400 (corpo vazio, campo nulo, valor inválido)
- [ ] #3 Cada exceção mapeada no `ApiExceptionHandler` tem teste do status e da mensagem devolvidos
- [ ] #4 Valores monetários entram e saem como string no JSON
- [ ] #5 Requisição sem token retorna 401
- [ ] #6 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->
