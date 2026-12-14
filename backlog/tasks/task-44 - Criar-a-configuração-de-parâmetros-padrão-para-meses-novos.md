---
id: TASK-44
title: Criar a configuração de parâmetros padrão para meses novos
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:28:49Z'
updated_date: '2026-12-14T02:55:22Z'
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
- [x] #1 O usuário consulta e altera os parâmetros padrão (percentuais e tetos de essenciais e lazer) numa tela de configurações
- [x] #2 Sem configuração salva, os padrões são essenciais 50%, lazer 30%, teto de essenciais R$ 1.300,00 e teto de lazer R$ 700,00
- [x] #3 O formulário de criar mês vem preenchido com os parâmetros padrão do usuário
- [x] #4 Alterar os parâmetros padrão não altera nenhum mês já criado (teste de integração)
- [x] #5 Os parâmetros padrão são por usuário, e um usuário não lê nem altera os de outro
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Migração V13: tabela parametros_padrao (usuario_id único, parametros_calculo jsonb com versaoEsquema).
2. ParametrosCalculo.PADRAO (50%, 30%, R$ 1.300, R$ 700).
3. ParametrosPadraoRepository (JdbcTemplate, upsert), ParametrosPadraoService (padrão quando não houver configuração, valida ao alterar), ParametrosPadraoController (GET/PUT /api/v1/parametros-padrao).
4. ValidacaoException.converter compartilhado entre MesService e ParametrosPadraoService.
5. Front: CamposParametros e parametrosFormulario em web/src/components; tela /configuracoes com item no menu; criação de mês preenchida com os padrões e alternâncias sempre ligadas (decisão do usuário em 2026-12-13); remove useUltimoMes do front.
6. Testes: domínio, service, controller, repositório, integração (inclui mês existente intacto e isolamento), migração.
7. Verificação: ./gradlew :server:test, pnpm --dir web lint, pnpm --dir web exec tsc -b.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decisões do usuário (2026-12-13): na criação do mês, as alternâncias de investir e lazer nascem sempre ligadas (só se herdam gastos fixos); tela em rota própria /configuracoes com item no menu.
Backend: tabela parametros_padrao (V13, uma linha por usuário, JSON no mesmo formato de ParametrosCalculo com versaoEsquema), ParametrosCalculo.PADRAO, GET/PUT /api/v1/parametros-padrao. O helper de validação do MesService virou ValidacaoException.converter, compartilhado.
Front: CamposParametros e parametrosFormulario movidos para web/src/components; nova ConfiguracoesScreen; formulário de criar mês usa useParametrosPadrao; useUltimoMes/obterUltimoMes removidos do front (o endpoint /meses/ultimo continua no backend).
Verificação: ./gradlew :server:test (suíte completa verde, com OrbStack ativo); pnpm --dir web lint; pnpm --dir web exec tsc -b; checagem da API no backend local (perfil local): GET devolve 50%/30%/1300.00/700.00 sem configuração, PUT grava e GET devolve o novo valor, PUT com soma > 100% responde 400, /configuracoes serve o SPA (200).
Pendente: verificação manual da tela no navegador (o front exige login real do Firebase), que sustenta os ACs #1 (tela) e #3.

Verificação manual da tela feita pelo usuário em 2026-12-13: /configuracoes mostra e salva os parâmetros padrão, e o formulário de criar mês vem preenchido com eles.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Parâmetros padrão por usuário para meses novos. Backend: tabela parametros_padrao (V13, uma linha por usuário, JSON de ParametrosCalculo com versaoEsquema), ParametrosCalculo.PADRAO (50%, 30%, R$ 1.300, R$ 700) quando não há configuração, GET/PUT /api/v1/parametros-padrao com validação (400), e ValidacaoException.converter compartilhado com o MesService. Front: tela /configuracoes com item no menu; o formulário de criar mês vem preenchido com os padrões e com investir e lazer ligados (decisão do usuário); campos de parâmetros movidos para web/src/components; useUltimoMes removido do front. Verificação: ./gradlew :server:test (suíte completa verde), pnpm --dir web lint, pnpm --dir web exec tsc -b, checagem da API no backend local e teste manual da tela pelo usuário. Fora do escopo: o endpoint /meses/ultimo continua no backend, agora sem uso no front.
<!-- SECTION:FINAL_SUMMARY:END -->
