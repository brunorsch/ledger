---
id: TASK-38
title: Criar testes unitários dos services com MockK
status: To Do
assignee: []
created_date: '2026-12-12T00:22:16Z'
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
- [ ] #1 Cada service tem sua classe de teste no mesmo pacote, com um `@Nested` por método público
- [ ] #2 `MesService`: criação com geração de lançamentos a partir dos gastos fixos ativos, rejeição de mês duplicado, referência inválida, mês inexistente ou de outro usuário, último mês, sumário e alteração de alternâncias
- [ ] #3 `LancamentoService`: criar, listar, alterar, marcar como pago com data, remover, valor inválido e as exceções de mês e lançamento não encontrados
- [ ] #4 `GastoFixoService`: criar, listar ativos, alterar, desativar e gasto fixo não encontrado
- [ ] #5 `UsuarioAutenticadoService`: usuário já existente, criação no primeiro login com o provedor do token e resolução local por header
- [ ] #6 Os testes verificam o que é salvo nos repositórios e não sobem o contexto Spring
- [ ] #7 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->
