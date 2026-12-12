---
id: TASK-43
title: Permitir editar os parâmetros de cálculo de um mês
status: To Do
assignee: []
created_date: '2026-12-12T00:28:49Z'
labels:
  - backend
  - frontend
dependencies: []
references:
  - TASK-29
  - TASK-31
priority: high
type: feature
ordinal: 43000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje percentuais e tetos são gravados na criação do mês e nunca mais mudam. O documento original pede o contrário: parâmetros fáceis de editar, e entre os critérios verificáveis está "alterar os parâmetros (percentuais, tetos) de um mês não altera nenhum mês já criado". Ou seja, o princípio de que o passado não muda protege os outros meses, e não impede editar o próprio mês. Como hoje não dá para editar, um erro de digitação deixa o mês quebrado para sempre, e é daí que vêm as TASK-29, TASK-31 e TASK-33. A edição deve passar pelas mesmas validações da criação (TASK-29).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 A API permite alterar percentuais e tetos de um mês do próprio usuário e responde 404 para mês de outro usuário
- [ ] #2 Alterar os parâmetros de um mês não altera os parâmetros nem a distribuição de nenhum outro mês (teste de integração)
- [ ] #3 A distribuição das sobras do mês passa a usar os novos parâmetros logo após a alteração
- [ ] #4 Parâmetros inválidos (percentual negativo, acima de 100% ou essenciais e lazer somando mais de 100%) são rejeitados com 400 e mensagem clara
- [ ] #5 A tela do mês permite editar os parâmetros fora da visualização principal, com os valores atuais preenchidos
<!-- AC:END -->
