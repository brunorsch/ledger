---
id: TASK-42
title: Enxugar os testes de integração da API
status: To Do
assignee: []
created_date: '2026-12-12T00:22:27Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-38
  - TASK-39
  - TASK-40
priority: medium
type: chore
ordinal: 42000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
São cerca de dez arquivos `*ApiTest` (umas 2.200 linhas), todos no pacote raiz, e cada um sobe o contexto completo com banco real. Depois das TASK-38, TASK-39 e TASK-40, boa parte dos cenários deles fica coberta nas camadas de baixo e passa a ser redundante: só deixa a suíte lenta e duplica JSON e helpers. A integração ponta a ponta deve ficar com o que só se verifica com tudo junto.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Por endpoint, a integração ponta a ponta mantém o caminho feliz e o isolamento entre usuários
- [ ] #2 Os cenários já cobertos por teste de service, controller ou repositório saem da integração
- [ ] #3 Continuam os testes que só fazem sentido ponta a ponta: migrações, segurança com token, empacotamento do front, health check e geração dos lançamentos de gastos fixos na criação do mês
- [ ] #4 Nenhum JSON de request ou helper de criação fica duplicado entre classes
- [ ] #5 Os testes ficam em pacotes que espelham o código de produção
- [ ] #6 O tempo de `./gradlew :server:test` antes e depois fica registrado nas notas da task
- [ ] #7 Cada critério verificável do documento do projeto continua coberto por pelo menos um teste
<!-- AC:END -->
