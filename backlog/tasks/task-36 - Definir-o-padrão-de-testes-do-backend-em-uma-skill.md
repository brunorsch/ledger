---
id: TASK-36
title: Definir o padrão de testes do backend em uma skill
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:00Z'
updated_date: '2026-12-12T01:35:21Z'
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
- [x] #1 Existe a skill `escrever-testes` em `.claude/skills/`, que diz quando usar cada tipo de teste: unitário de domínio, unitário de service com MockK, fatia de controller com `@WebMvcTest` e `@MockkBean`, repositório com PostgreSQL real e integração ponta a ponta da API
- [x] #2 A skill fixa o nome dos testes em camelCase no formato `deve<Resultado>Quando<Condicao>`, com `@Nested` agrupando os testes de cada método público
- [x] #3 A skill define onde ficam as fixtures e como usá-las: valores padrão fixos, sobrescrevendo só o que importa para o teste
- [x] #4 A skill traz um exemplo curto de cada tipo de teste, escrito com classes do Ledger
- [x] #5 A skill define que a integração ponta a ponta cobre o caminho feliz de cada endpoint e o isolamento entre usuários, e que validação de entrada, mapeamento de erros e regras de service são testados nas camadas de baixo
- [x] #6 A seção Testes do AGENTS.md resume as regras e aponta para a skill
- [x] #7 A skill `executar-task` manda usar a skill `escrever-testes` ao escrever testes
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Criar .claude/skills/escrever-testes/SKILL.md: quando usar cada tipo de teste, estrutura (classe por classe, @Nested por método, deve<Resultado>Quando<Condicao>, AAA, @ParameterizedTest no lugar de laço), fixtures em fixture/ com valores fixos, suporte em suporte/, Clock fixo, e um exemplo de cada tipo com GastoFixo. 2. Validar os exemplos de @WebMvcTest e @DataJdbcTest num rascunho temporário, descartado depois, e registrar as dependências descobertas na TASK-37. 3. Resumir as regras na seção Testes do AGENTS.md, apontando para a skill. 4. A skill executar-task manda usar escrever-testes.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Os exemplos de @WebMvcTest (4 testes) e @DataJdbcTest (1 teste) foram validados num rascunho temporário, rodando com ./gradlew :server:test --tests, e depois descartados; o build.gradle.kts voltou ao estado anterior. Para a fatia de controller rodar no Spring Boot 4, foi preciso adicionar spring-boot-starter-security-oauth2-resource-server-test, o que está registrado na TASK-37. A skill já usa os pacotes fixture/ e suporte/ e o Clock injetado, que a TASK-37 cria.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Criada a skill escrever-testes (.claude/skills/escrever-testes/SKILL.md). Ela define qual teste usar em cada camada (domínio, service com MockK, controller com @WebMvcTest e @MockkBean, repositório com @DataJdbcTest e PostgreSQL real, integração ponta a ponta), os nomes deve<Resultado>Quando<Condicao> com @Nested por método, as fixtures com valores fixos em fixture/ e o suporte em suporte/. Também define que a integração fica só com o caminho feliz e o isolamento entre usuários, e traz um exemplo de cada tipo com as classes de gasto fixo. Os exemplos de controller e de repositório foram rodados num rascunho descartado depois. A seção Testes do AGENTS.md resume as regras e aponta para a skill, e a executar-task manda usá-la. Só documentação: nenhum código de produção ou de teste mudou.
<!-- SECTION:FINAL_SUMMARY:END -->
