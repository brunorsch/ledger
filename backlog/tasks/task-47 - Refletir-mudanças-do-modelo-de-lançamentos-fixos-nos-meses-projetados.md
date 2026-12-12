---
id: TASK-47
title: Refletir mudanças do modelo de lançamentos fixos nos meses projetados
status: To Do
assignee: []
created_date: '2026-12-12T00:29:17Z'
labels:
  - backend
  - frontend
dependencies:
  - TASK-46
  - TASK-45
priority: medium
type: feature
ordinal: 47000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje o modelo de gastos fixos só gera cópias quando o mês é criado. Como o usuário projeta vários meses à frente, mudar um item (o aluguel, por exemplo) não chega aos meses já projetados, e ele volta a editar mês a mês, que é exatamente a dor de "Despesas fixas precisam ser copiadas" do documento original. Decisão do usuário em 2026-12-11: os meses projetados acompanham o modelo até serem abertos. O documento exige que lançamentos editados à mão sejam preservados ("as coisas dinâmicas precisam ser editáveis") e que o futuro não afete o passado.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Criar um item ativo no modelo adiciona o lançamento correspondente em cada mês projetado
- [ ] #2 Alterar descrição ou valor de um item atualiza o lançamento correspondente nos meses projetados
- [ ] #3 Desativar um item remove o lançamento correspondente dos meses projetados
- [ ] #4 Um lançamento vindo do modelo que o usuário editou ou removeu à mão num mês projetado não é alterado nem recriado
- [ ] #5 Meses abertos e fechados não mudam quando o modelo muda (teste de integração)
<!-- AC:END -->
