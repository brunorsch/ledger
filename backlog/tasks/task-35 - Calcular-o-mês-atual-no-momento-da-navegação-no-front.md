---
id: TASK-35
title: Calcular o mês atual no momento da navegação no front
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T01:04:38Z'
labels:
  - bug
  - frontend
dependencies: []
references:
  - web/src/layout/AppLayout.tsx
  - web/src/App.tsx
priority: low
type: bug
ordinal: 35000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O link do Balanço no `AppLayout` e o redirecionamento da rota inicial em `App.tsx` calculam `mesAtual()` uma única vez, quando o módulo carrega. Se o app fica aberto durante a virada do mês, esses atalhos continuam levando ao mês anterior até a página ser recarregada.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Com o app aberto durante a virada do mês, o link do Balanço e a rota inicial levam ao mês corrente sem recarregar a página
- [x] #2 Os demais usos de mesAtual continuam funcionando como hoje
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 Verificado com `pnpm --dir web lint`, `pnpm --dir web exec tsc -b` e teste manual simulando a virada do mês
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Componente RedirecionarParaMesAtual (web/src/layout) calcula mesAtual() a cada renderização. 2. App.tsx usa o componente na rota inicial e no curinga, no lugar do Navigate montado quando o módulo carrega. 3. O link do Balanço no AppLayout aponta para a rota inicial, que redireciona para o mês corrente no momento do clique. 4. Os demais usos de mesAtual (loader de referência inválida, Header e atalho Ctrl+H) já calculavam na hora e não mudam.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Virada do mês simulada no navegador: o componente foi montado num createMemoryRouter no Vite, com o relógio do navegador fixado em 2026-11-30 23:59. A rota / levou a /meses/2026-11. Depois de trocar o relógio para 2026-12-01 00:01 e navegar de novo para /, sem recarregar, a rota levou a /meses/2026-12. A tela completa não abre neste Mac sem a configuração do Firebase do front. pnpm --dir web lint e tsc -b passam.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
O link do Balanço e a rota inicial passaram a calcular o mês corrente no momento da navegação. O novo componente RedirecionarParaMesAtual monta o Navigate a cada renderização e é usado na rota inicial e no curinga do App.tsx. O link do Balanço aponta para a rota inicial. Os outros usos de mesAtual já calculavam na hora e não mudaram. Verificado com pnpm --dir web lint, pnpm --dir web exec tsc -b e uma simulação da virada do mês no navegador (30/11 23:59 → /meses/2026-11; 01/12 00:01, sem recarregar → /meses/2026-12).
<!-- SECTION:FINAL_SUMMARY:END -->
