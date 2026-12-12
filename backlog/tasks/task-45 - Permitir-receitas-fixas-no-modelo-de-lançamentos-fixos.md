---
id: TASK-45
title: Permitir receitas fixas no modelo de lançamentos fixos
status: To Do
assignee: []
created_date: '2026-12-12T00:28:49Z'
labels:
  - backend
  - frontend
dependencies: []
priority: high
type: feature
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje os gastos fixos só geram despesas quando o mês é criado, então o salário, que é a principal receita, tem que ser lançado à mão todo mês. O documento original diz que o salário líquido é digitado e fica gravado em cada mês, e que a entrada normalmente é só o salário. Decisão do usuário em 2026-12-11: em vez de um parâmetro de salário, o modelo de gastos fixos passa a aceitar receitas fixas, o que também serve para benefícios recorrentes. Como o nome "gastos fixos" deixa de descrever o modelo, confirme o novo nome (por exemplo, "lançamentos fixos") com o usuário antes do plano.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Um item do modelo pode ser despesa ou receita, e os itens que já existem continuam como despesa
- [ ] #2 Criar um mês gera uma receita para cada receita fixa ativa, com descrição e valor copiados
- [ ] #3 Alterar ou adicionar uma receita fixa não altera os lançamentos dos meses já criados (teste de integração)
- [ ] #4 A tela do modelo permite escolher o tipo ao criar e editar, e mostra despesas e receitas separadas
<!-- AC:END -->
