---
id: TASK-43
title: Permitir editar os parâmetros de cálculo de um mês
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:28:49Z'
updated_date: '2026-12-13T19:26:14Z'
labels:
  - backend
  - frontend
dependencies: []
references:
  - TASK-29
  - TASK-31
priority: high
type: feature
ordinal: 43000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje percentuais e tetos são gravados na criação do mês e nunca mais mudam. O documento original pede o contrário: parâmetros fáceis de editar, e entre os critérios verificáveis está "alterar os parâmetros (percentuais, tetos) de um mês não altera nenhum mês já criado". Ou seja, o princípio de que o passado não muda protege os outros meses, e não impede editar o próprio mês. Como hoje não dá para editar, um erro de digitação deixa o mês quebrado para sempre, e é daí que vêm as TASK-29, TASK-31 e TASK-33. A edição deve passar pelas mesmas validações da criação (TASK-29).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 A API permite alterar percentuais e tetos de um mês do próprio usuário e responde 404 para mês de outro usuário
- [x] #2 Alterar os parâmetros de um mês não altera os parâmetros nem a distribuição de nenhum outro mês (teste de integração)
- [x] #3 A distribuição das sobras do mês passa a usar os novos parâmetros logo após a alteração
- [x] #4 Parâmetros inválidos (percentual negativo, acima de 100% ou essenciais e lazer somando mais de 100%) são rejeitados com 400 e mensagem clara
- [x] #5 A tela do mês permite editar os parâmetros fora da visualização principal, com os valores atuais preenchidos
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Backend: PUT /api/v1/meses/{id}/parametros-calculo com corpo ParametrosCalculo e resposta MesResponse. MesService.alterarParametrosCalculo busca o mês do usuário (404), valida com ParametrosCalculo.validar() (400) e grava a cópia; helper privado compartilha a conversão para ValidacaoException com criar. KDoc de ParametrosCalculo corrigido.
2. Testes: MesServiceTest, MesControllerTest e MesApiTest com @Nested AlterarParametrosCalculo (novos parâmetros na distribuição, outro mês intacto, 404 para outro usuário, 400 para inválidos).
3. Front: ParametrosCalculoCorpo, client e hook useAlterarParametrosCalculo; parametrosFormulario.ts e CamposParametros.tsx compartilhados com FormularioCriarMes; FormularioParametrosMes num Modal aberto por botão Editar parâmetros no BlocoConfiguracoes, pré-preenchido.
4. Verificação: ./gradlew :server:test, pnpm --dir web lint, pnpm --dir web exec tsc -b.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Backend: PUT /api/v1/meses/{id}/parametros-calculo (corpo ParametrosCalculo, resposta MesResponse). A conversão IllegalArgumentException -> ValidacaoException virou o helper privado executarValidacao, usado por criar e por alterarParametrosCalculo. Para rodar os testes neste Mac foi preciso JAVA_HOME do openjdk@25 do Homebrew e DOCKER_HOST apontando para o socket do OrbStack (TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock).

Front: tipo ParametrosCalculoCorpo, client alterarParametrosCalculo (PUT) e hook useAlterarParametrosCalculo (invalida sumário, mês e último mês). Campos e regras do formulário extraídos para CamposParametros.tsx e parametrosFormulario.ts, usados pelo FormularioCriarMes (sem mudança de comportamento) e pelo novo FormularioParametrosMes, aberto num Modal pelo botão Editar parâmetros do BlocoConfiguracoes e pré-preenchido com os parâmetros do mês. pnpm --dir web lint e pnpm --dir web exec tsc -b passam. Evidência dos ACs: #1 MesServiceTest/MesControllerTest (404) e MesApiTest.deveRetornar404SemAlterarQuandoMesForDeOutroUsuario; #2 MesApiTest.deveManterParametrosEDistribuicaoDosOutrosMeses; #3 MesApiTest.deveDistribuirAsSobrasComOsNovosParametros; #4 MesServiceTest (ValidacaoException sem salvar) e MesControllerTest (400 com mensagem e corpo inválido). AC #5 depende do teste manual na tela, que exige login no Firebase: fica para o usuário.

AC #5 confirmado pelo usuário na revisão (2026-12-13): editar parâmetros pela tela do mês, com os valores atuais preenchidos, testado manualmente.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Os parâmetros de cálculo de um mês passaram a ser editáveis. Backend: PUT /api/v1/meses/{id}/parametros-calculo recebe o ParametrosCalculo completo, valida com as mesmas regras da criação (400 com mensagem) e regrava só o snapshot do mês do usuário (404 para mês de outro usuário); a distribuição das sobras já usa os novos valores no GET seguinte, e os outros meses não mudam. Front: botão Editar parâmetros no bloco Configurações abre um modal com os valores atuais; os campos e a validação foram componentizados e reaproveitados no formulário de criar mês. Verificado com ./gradlew :server:test (367 testes, 0 falhas), pnpm --dir web lint, pnpm --dir web exec tsc -b e teste manual da tela feito pelo usuário. Observação: um mês antigo com fração como 0.333 aparece como 33% no formulário e, se salvo, passa a 0.33.
<!-- SECTION:FINAL_SUMMARY:END -->
