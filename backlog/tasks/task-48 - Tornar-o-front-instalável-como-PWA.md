---
id: TASK-48
title: Tornar o front instalável como PWA
status: To Do
assignee: []
created_date: '2026-12-12T00:29:17Z'
labels:
  - frontend
dependencies: []
priority: medium
type: feature
ordinal: 48000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Um dos problemas que motivaram o projeto é que a planilha é chata de mexer no celular. O documento original decide começar com design responsivo, para abrir como PWA no celular, usado para edição rápida e consulta. O layout já é responsivo, mas o app não tem manifest nem service worker, então não pode ser instalado. O backend já devolve o `index.html` sem cache e os assets com hash em cache longo, como o documento pede. O PWA exige HTTPS em produção. Se a implementação usar uma lib nova (por exemplo, `vite-plugin-pwa`), ela precisa de aprovação do usuário.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 O app pode ser instalado na tela inicial do Android (Chrome) e do iOS (Safari) e abre em modo standalone, com nome e ícone do Ledger
- [ ] #2 Nenhuma resposta da API é guardada em cache pelo service worker
- [ ] #3 Depois de um deploy, o app instalado carrega a versão nova sem precisar ser reinstalado
- [ ] #4 O login com Firebase funciona dentro do app instalado
<!-- AC:END -->
