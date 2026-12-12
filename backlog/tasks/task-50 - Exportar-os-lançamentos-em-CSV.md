---
id: TASK-50
title: Exportar os lançamentos em CSV
status: To Do
assignee: []
created_date: '2026-12-12T00:29:17Z'
labels:
  - backend
  - frontend
dependencies: []
priority: medium
type: feature
ordinal: 50000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Como o banco é a única cópia do histórico, o usuário quer, além do backup automático, poder baixar os próprios dados e abri-los na planilha (sugestão 10 do documento original, decisão de 2026-12-11). O usuário usa Google Sheets em português.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Um botão no app baixa um CSV com todos os lançamentos do usuário: mês de referência, tipo, descrição, valor, pago e data de pagamento
- [ ] #2 O arquivo abre no Google Sheets em português com valores e datas reconhecidos sem ajuste manual
- [ ] #3 Os valores saem exatos, sem passar por ponto flutuante
- [ ] #4 O CSV contém só os dados do usuário autenticado (teste de integração)
<!-- AC:END -->
