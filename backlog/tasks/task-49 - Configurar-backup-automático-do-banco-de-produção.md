---
id: TASK-49
title: Configurar backup automático do banco de produção
status: To Do
assignee: []
created_date: '2026-12-12T00:29:17Z'
labels:
  - infra
dependencies: []
references:
  - compose.prod.yml
priority: high
type: chore
ordinal: 49000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O documento original define que o histórico antigo fica na planilha e o passado novo só existe no app. Por isso o banco é a única cópia dos dados, e a sugestão 10 pede backup automático antes de haver dados reais. Decisão do usuário em 2026-12-11: backup automático do Postgres mais exportação CSV no app (task separada). A produção sobe com `compose.prod.yml`, e a conexão vem de `DB_URL`, `DB_USER` e `DB_PASSWORD`. Nenhuma credencial pode ir para o repositório.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Um backup completo do banco de produção é gerado automaticamente uma vez por dia
- [ ] #2 As cópias ficam fora do servidor onde o banco roda
- [ ] #3 As cópias com mais de 30 dias são apagadas automaticamente
- [ ] #4 A restauração foi testada uma vez num banco vazio, e o passo a passo está documentado no AGENTS.md
- [ ] #5 Nenhuma credencial do banco ou do destino das cópias fica no repositório
<!-- AC:END -->
