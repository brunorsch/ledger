---
id: TASK-28
title: >-
  Corrigir distribuição das sobras com alternâncias desligadas conforme o
  documento
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T00:36:37Z'
labels:
  - bug
  - backend
  - dominio
dependencies:
  - TASK-4
references:
  - >-
    server/src/main/kotlin/br/dev/brunorsch/ledger/server/domain/DistribuicaoSobras.kt
documentation:
  - >-
    /home/brunorsch/Documents/Obsidian/Projetos/Projetos/Ledger/Ledger -
    Projeto.md
priority: high
type: bug
ordinal: 28000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
A distribuição implementada na TASK-4 diverge da seção "Toggles de investir e de lazer" do `Ledger - Projeto.md`. Com investir desligado, o código divide todo o valor que sobra após os essenciais base usando o percentual de lazer do snapshot. Com lazer desligado, divide esse mesmo valor ao meio entre essenciais e reservas. O documento pede outra regra. Investir desligado redistribui só a parte das reservas, 70/30 entre essenciais e lazer, observando o teto de lazer e ignorando o de essenciais. Lazer desligado divide só a parte do lazer, 50/50 entre essenciais e reservas, respeitando o teto de essenciais, e o excedente escorre para reservas. A divergência aparece quando o restante fica abaixo dos tetos (ex.: restante 1.193,08 com investir desligado dá hoje 1.014,12 / 178,96 / 0,00). O usuário confirmou em 2026-11-01 que vale o documento. A distribuição é calculada na leitura, então a correção também muda o que é exibido nos meses já criados com alguma alternância desligada: confirme com o usuário se isso é aceitável antes de implementar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Investir desligado e lazer ligado: a parte das reservas da regra base vai 70% para essenciais e 30% para lazer; o lazer respeita o teto de lazer, o excedente vai para essenciais e o teto de essenciais é ignorado
- [x] #2 Lazer desligado e investir ligado: a parte do lazer da regra base vai 50% para essenciais e 50% para reservas; essenciais respeita o teto de essenciais e o excedente vai para reservas
- [x] #3 Com percentuais 50%/30% e tetos R$ 1.300/R$ 700 (valores em essenciais / lazer / reservas), restante 1.193,08: investir desligado → 763,57 / 429,51 / 0,00; lazer desligado → 775,50 / 0,00 / 417,58
- [x] #4 Com os mesmos parâmetros, restante 5.000,00: investir desligado → 4.300,00 / 700,00 / 0,00; lazer desligado → 1.300,00 / 0,00 / 3.700,00
- [x] #5 As proporções 70/30 e 50/50 são fixas e não dependem dos percentuais do snapshot: com essenciais 50%, lazer 40%, restante 1.000,00 e investir desligado → 570,00 / 430,00 / 0,00
- [x] #6 Com as duas alternâncias desligadas, todo o restante vai para essenciais, e em todos os casos essenciais + lazer + reservas = restante
- [x] #7 O endpoint de sumário e distribuição do mês reflete a nova regra (teste de integração)
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. DistribuicaoSobras.calcular: manter a regra base; investir desligado redistribui só as reservas da regra base, 30% para lazer (teto de lazer, excedente para essenciais) e o resto para essenciais; lazer desligado divide só o lazer da regra base, metade para essenciais (teto de essenciais, excedente para reservas) e metade para reservas. Proporções 70/30 e 50/50 fixas, independentes do snapshot. 2. Atualizar KDoc. 3. DistribuicaoSobrasTest: trocar os cenários antigos pelos exemplos dos ACs #3-#5 e manter soma e ambos desligados. 4. MesSumarioApiTest e MesAlternanciasApiTest: ajustar os valores esperados para a nova regra (AC #7). 5. ./gradlew :server:test.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Usuário confirmou em 2026-12-11 que é aceitável a distribuição dos meses já criados com alternância desligada passar a seguir a nova regra (é calculada na leitura). Ambiente local deste Mac: JAVA_HOME do openjdk@25 do Homebrew, pnpm 12.11.2 global, e DOCKER_HOST=unix://$HOME/.orbstack/run/docker.sock com TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock para o Testcontainers achar o OrbStack.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
DistribuicaoSobras.calcular passou a aplicar as alternâncias sobre a regra base, como no documento. Com investir desligado, as reservas vão 30% para lazer (limitado ao teto, com o excedente indo para essenciais, sem teto) e o resto para essenciais. Com lazer desligado, o lazer é dividido ao meio entre essenciais (limitado ao teto, com o excedente indo para reservas) e reservas. As proporções 70/30 e 50/50 são fixas. Testes: os cenários antigos de alternância em DistribuicaoSobrasTest foram trocados pelos exemplos dos ACs (1.193,08, 5.000,00 e o caso 50%/40%), e os valores esperados em MesSumarioApiTest e MesAlternanciasApiTest foram ajustados. Verificado com ./gradlew :server:test: 145 testes, 0 falhas. Efeito: meses já criados com alguma alternância desligada passam a exibir a nova distribuição (aceito pelo usuário).
<!-- SECTION:FINAL_SUMMARY:END -->
