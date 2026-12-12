---
id: TASK-32
title: Normalizar Dinheiro sempre para escala 2
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T01:00:32Z'
labels:
  - bug
  - backend
  - dominio
dependencies: []
references:
  - server/src/main/kotlin/br/dev/brunorsch/ledger/server/domain/Dinheiro.kt
documentation:
  - >-
    /home/brunorsch/Documents/Obsidian/Projetos/Projetos/Ledger/Ledger -
    Projeto.md
priority: medium
type: bug
ordinal: 32000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O `Ledger - Projeto.md` define que o dinheiro tem sempre escala 2 e que o tipo normaliza a escala na criação. `Dinheiro.normalizar` só arredonda quando a escala passa de 2, então `Dinheiro("10")` e `Dinheiro("10.5")` ficam com escala 0 e 1. Com isso, dois valores iguais podem ser diferentes no `equals`, e o formato do valor depende de onde ele veio.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Todo Dinheiro criado tem escala 2: "10" → 10.00, "10.5" → 10.50 e "10.005" → 10.01 (HALF_UP)
- [x] #2 Valores negativos criados com allowNegative seguem a mesma normalização
- [x] #3 Dinheiro("10") e Dinheiro("10.00") são iguais
- [x] #4 Valores monetários nas respostas da API sempre têm duas casas decimais
- [x] #5 Testes unitários cobrem escala menor, igual e maior que 2
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Dinheiro.normalizar sempre aplica setScale(2, HALF_UP), também no allowNegative e no ZERO. 2. KDoc atualizado (equals passa a valer para valores iguais). 3. DinheiroTest: escalas menor, igual e maior que 2, negativos e igualdade. 4. LancamentoApiTest: valor 10.5 volta como 10.50 no lançamento e no sumário.
<!-- SECTION:PLAN:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Dinheiro passou a ter sempre escala 2: a normalização aplica setScale(2, HALF_UP) em toda criação, inclusive com allowNegative ("10" → 10.00, "10.5" → 10.50, "10.005" → 10.01, "-10.5" → -10.50). Com isso, Dinheiro("10") e Dinheiro("10.00") são iguais no equals e no hashCode, e as respostas da API sempre trazem duas casas. O KDoc foi atualizado, e saiu o teste antigo que afirmava que escalas diferentes não eram iguais. Testes: casos parametrizados em DinheiroTest e um teste em LancamentoApiTest (10.5 volta como 10.50 no lançamento e nas receitas do sumário). Verificado com ./gradlew :server:test: 172 testes, 0 falhas.
<!-- SECTION:FINAL_SUMMARY:END -->
