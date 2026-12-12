---
id: TASK-38
title: Criar testes unitários dos services com MockK
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:16Z'
updated_date: '2026-12-12T01:47:13Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
priority: medium
type: task
ordinal: 38000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As regras dos services (`MesService`, `LancamentoService`, `GastoFixoService` e `UsuarioAutenticadoService`) só são exercitadas por testes de API, com o contexto completo e banco real. Para testar um cenário de erro, é preciso montar o estado no banco, e quando o teste falha ele aponta para o endpoint, não para a regra. No sicredi-sessao-votacao (`SessaoVotacaoServiceTest`), cada service tem teste unitário com os repositórios mockados e verifica o que foi salvo.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Cada service tem sua classe de teste no mesmo pacote, com um `@Nested` por método público
- [x] #2 `MesService`: criação com geração de lançamentos a partir dos gastos fixos ativos, rejeição de mês duplicado, referência inválida, mês inexistente ou de outro usuário, último mês, sumário e alteração de alternâncias
- [x] #3 `LancamentoService`: criar, listar, alterar, marcar como pago com data, remover, valor inválido e as exceções de mês e lançamento não encontrados
- [x] #4 `GastoFixoService`: criar, listar ativos, alterar, desativar e gasto fixo não encontrado
- [x] #5 `UsuarioAutenticadoService`: usuário já existente, criação no primeiro login com o provedor do token e resolução local por header
- [x] #6 Os testes verificam o que é salvo nos repositórios e não sobem o contexto Spring
- [x] #7 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Uma classe de teste por service em service/, com @Nested por método público, repositórios mockados com MockK e relógio fixo (RelogioFixture). 2. MesServiceTest: criar (dados e criadoEm, gastos fixos ativos viram despesas, duplicado vira MesJaExiste, referência e parâmetros inválidos), gerarLancamentosDeGastosFixos (guarda), obterPorIdPublico, obterUltimo, obterPorReferencia (formato inválido parametrizado), obterSumario e alterarAlternancias. 3. LancamentoServiceTest: criar, listar, alterar (pago com data do relógio, despago limpa a data, receita), remover, valor zero e não encontrados. 4. GastoFixoServiceTest: criar, listar, alterar parcial, desativar e não encontrado. 5. UsuarioAutenticadoServiceTest: usuário existente, primeiro login com provedor, MDC, principal local, principal desconhecido e resolverLocal com JdbcTemplate mockado.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
O cenário de valor negativo não cabe no teste de service: o construtor de Dinheiro já rejeita negativos (IllegalArgumentException) antes de chegar ao service, então o service só valida o zero. O valor negativo no JSON deve ser coberto no teste de controller (TASK-39). O UsuarioAutenticadoService usa JdbcTemplate direto, então o teste mocka o JdbcTemplate; o SQL real continua coberto pelos testes de API de primeiro login.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Os quatro services de negócio ganharam teste unitário com MockK, sem contexto Spring: MesServiceTest, LancamentoServiceTest, GastoFixoServiceTest e UsuarioAutenticadoServiceTest, com um @Nested por método público. Os testes conferem o que é gravado nos repositórios (com slot), as datas vindas do relógio fixo e cada exceção de negócio, inclusive mês e lançamento de outro usuário. Usam as fixtures e o padrão da skill escrever-testes. Verificado com ./gradlew :server:test (229 testes, 0 falhas; 50 novos nos services).
<!-- SECTION:FINAL_SUMMARY:END -->
