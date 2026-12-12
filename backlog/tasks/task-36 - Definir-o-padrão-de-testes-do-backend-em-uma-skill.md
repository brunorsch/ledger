---
id: TASK-36
title: Definir o padrão de testes do backend em uma skill
status: To Do
assignee: []
created_date: '2026-12-12T00:22:00Z'
labels:
  - testes
  - backend
dependencies: []
references:
  - https://github.com/brunorsch/sicredi-sessao-votacao
  - AGENTS.md
  - .claude/skills/executar-task/SKILL.md
priority: high
type: docs
ordinal: 36000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A suíte do backend cobre os critérios de aceite, mas virou quase toda teste de integração. Cada teste de API sobe o contexto Spring completo com PostgreSQL via Testcontainers, os services não têm teste unitário e os controllers não têm teste de fatia. Os JSONs de request e os helpers `criarMes` e `criarLancamento` estão copiados em vários arquivos, os nomes não seguem padrão e há comentários `// AC #n` amarrando testes a tasks. O usuário quer testes no padrão do repositório sicredi-sessao-votacao: uma classe de teste por classe de produção, no mesmo pacote, com `@Nested` por método, mocks nos services e `@WebMvcTest` nos controllers. Decisões do usuário em 2026-12-11: MockK e springmockk como libs de mock (instalação aprovada); nomes em camelCase no formato `deve<Resultado>Quando<Condicao>`, como no sicredi; dados de teste por fixtures com valores padrão fixos, sem geração aleatória; e o padrão registrado numa skill do Claude Code, para as próximas tasks seguirem. Diferença intencional em relação ao sicredi: a integração continua com PostgreSQL real (Testcontainers), nunca H2, conforme o AGENTS.md.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Existe a skill `escrever-testes` em `.claude/skills/`, que diz quando usar cada tipo de teste: unitário de domínio, unitário de service com MockK, fatia de controller com `@WebMvcTest` e `@MockkBean`, repositório com PostgreSQL real e integração ponta a ponta da API
- [ ] #2 A skill fixa o nome dos testes em camelCase no formato `deve<Resultado>Quando<Condicao>`, com `@Nested` agrupando os testes de cada método público
- [ ] #3 A skill define onde ficam as fixtures e como usá-las: valores padrão fixos, sobrescrevendo só o que importa para o teste
- [ ] #4 A skill traz um exemplo curto de cada tipo de teste, escrito com classes do Ledger
- [ ] #5 A skill define que a integração ponta a ponta cobre o caminho feliz de cada endpoint e o isolamento entre usuários, e que validação de entrada, mapeamento de erros e regras de service são testados nas camadas de baixo
- [ ] #6 A seção Testes do AGENTS.md resume as regras e aponta para a skill
- [ ] #7 A skill `executar-task` manda usar a skill `escrever-testes` ao escrever testes
<!-- AC:END -->
