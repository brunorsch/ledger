---
id: TASK-46
title: Adicionar estados projetado, aberto e fechado ao mês
status: To Do
assignee: []
created_date: '2026-12-12T00:29:17Z'
labels:
  - backend
  - frontend
dependencies: []
priority: medium
type: feature
ordinal: 46000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O documento original diz que você foca no mês atual, mexe às vezes no passado e muito no futuro, para prever os próximos meses. A sugestão 4 do documento propõe os estados projetado, aberto e fechado, e permite editar um mês fechado só com confirmação. O usuário escolheu esse caminho em 2026-12-11. Os estados já aparecem no glossário do AGENTS.md, mas não existem no código. São a base para os meses projetados acompanharem o modelo de lançamentos fixos (task dependente). Antes do plano, confirme com o usuário as transições: se o projetado vira aberto sozinho na virada do mês ou por ação do usuário, se o aberto é fechado à mão ou automaticamente, e se um mês fechado pode ser reaberto.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Todo mês tem um estado: projetado, aberto ou fechado
- [ ] #2 As transições entre estados seguem a regra confirmada com o usuário, registrada nas notas da task e coberta por testes unitários
- [ ] #3 Os meses que já existem recebem um estado pela mesma regra, via migração
- [ ] #4 Alterar lançamentos, parâmetros ou alternâncias de um mês fechado pede confirmação na tela
- [ ] #5 O estado aparece na tela do mês e na navegação entre meses
<!-- AC:END -->
