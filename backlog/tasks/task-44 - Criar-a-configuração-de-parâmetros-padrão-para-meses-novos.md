---
id: TASK-44
title: Criar a configuração de parâmetros padrão para meses novos
status: To Do
assignee: []
created_date: '2026-12-12T00:28:49Z'
labels:
  - backend
  - frontend
dependencies: []
references:
  - TASK-33
priority: high
type: feature
ordinal: 44000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O documento original pede uma função própria para parametrização ("Parâmetros fixos com melhores edições"), para não precisar caçar célula ou editar AppScript quando muda a proporção entre gastos, lazer e investimento. Hoje não há onde definir os parâmetros: o formulário de criar mês herda os do último mês, e o primeiro mês nasce com tetos zerados (TASK-33). Com os padrões configuráveis, o mês novo passa a nascer com eles, e não mais com os do último mês. Os valores iniciais vêm do documento: essenciais 50% com teto de R$ 1.300 e lazer 30% com teto de R$ 700. Se esta task for feita, a TASK-33 provavelmente perde o sentido: confirme com o usuário se ela deve ser arquivada.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 O usuário consulta e altera os parâmetros padrão (percentuais e tetos de essenciais e lazer) numa tela de configurações
- [ ] #2 Sem configuração salva, os padrões são essenciais 50%, lazer 30%, teto de essenciais R$ 1.300,00 e teto de lazer R$ 700,00
- [ ] #3 O formulário de criar mês vem preenchido com os parâmetros padrão do usuário
- [ ] #4 Alterar os parâmetros padrão não altera nenhum mês já criado (teste de integração)
- [ ] #5 Os parâmetros padrão são por usuário, e um usuário não lê nem altera os de outro
<!-- AC:END -->
