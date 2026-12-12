---
id: TASK-31
title: Enviar percentuais da criação de mês sem erro de ponto flutuante
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-11-01T06:52:00Z'
updated_date: '2026-12-12T00:57:47Z'
labels:
  - bug
  - frontend
dependencies: []
references:
  - web/src/screen/BalancoScreen/components/FormularioCriarMes.tsx
priority: medium
type: bug
ordinal: 31000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
O `FormularioCriarMes` divide por 100, como `number`, o percentual digitado antes de enviar à API. 33,3% vira 0.33299999999999996 e o backend grava esse valor no snapshot; com restante 15,00, os essenciais saem 4,99 em vez de 5,00. O erro fica gravado no mês para sempre, porque o snapshot não muda. O AGENTS.md proíbe aritmética de dinheiro no front, e o mesmo cuidado vale para os percentuais que entram no cálculo.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 O campo de percentual aceita só um inteiro de 0 a 100, sem separador decimal, com placeholder 0 e o símbolo % ao lado
- [x] #2 O percentual chega à API como fração exata, montada sem divisão em ponto flutuante (33 → 0.33; 50 → 0.5; 5 → 0.05; 100 → 1)
- [x] #3 Um mês com essenciais em 33% e restante 15,00 mostra essenciais R$ 4,95
- [x] #4 O pré-preenchimento a partir de um mês existente mostra o percentual gravado como inteiro (0.3 → 30; frações antigas como 0.333 aparecem arredondadas, 33)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 Verificado com `pnpm --dir web lint`, `pnpm --dir web exec tsc -b` e teste manual (o projeto não tem testes de front)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. web/src/format/percentual.ts: extrai só dígitos do percentual (0 a 100) e monta a fração por texto (33 → 0.33). 2. Componente CampoPercentual: só dígitos, bloqueia acima de 100, placeholder 0 e % como sufixo visual. 3. FormularioCriarMes usa o CampoPercentual; a soma é validada em inteiros. 4. Pré-preenchimento mostra o percentual inteiro. 5. Teste de API: essenciais 0.33 com restante 15,00 dão 4,95.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Verificação da conversão com script Node (node --experimental-strip-types) sobre web/src/format/percentual.ts: 33,3 → 0.333, 50 → 0.5, 100 → 1, 0,5 → 0.005; 100,1 e 33,33 rejeitados; 0.33299999999999996 é exibido como 33,3; e 70,1 + 29,9 somam exatamente 1000 décimos (antes, a soma em ponto flutuante podia rejeitar 100%). O lado do backend do AC #2 está coberto em MesSumarioApiTest (0.333 com restante 15,00 → 5.00). O teste manual na tela não foi feito pelo agente, porque o login exige uma conta Firebase do usuário; o item da DoD fica para o usuário conferir.

Ajuste pedido na revisão: a tecla decimal do teclado numérico (code NumpadDecimal), que produz "." ou "," conforme o layout do sistema, passa a inserir sempre a vírgula nos campos de percentual. Criado o componente reutilizável web/src/components/CampoPercentual.tsx, usado nos dois percentuais do FormularioCriarMes. O CampoValor não muda: a máscara de centavos ignora separadores. Verificado montando o componente no Vite e disparando keydown: "33" + NumpadDecimal vira "33," com o cursor depois da vírgula; com texto selecionado, a vírgula substitui a seleção; a tecla de ponto comum não é interceptada. pnpm --dir web lint e tsc -b passam.

Decisão do usuário na revisão (2026-12-11): percentuais são inteiros de 0 a 100, sem casas decimais, com placeholder 0 e o % ao lado. Isso substitui o ajuste anterior da tecla decimal do teclado numérico, que deixou de fazer sentido, e os critérios foram reescritos. Os campos de dinheiro já usavam a máscara em centavos da TASK-27 (CampoValor) em todos os formulários. Verificado digitando de verdade no navegador, com os componentes montados no Vite: no percentual, "3,5a" vira "35" e um "0" a mais é recusado (350 > 100); no dinheiro, vazio mostra R$ 0,00 e "15000" vira R$ 150,00. A conversão foi conferida com script Node (33 → 0.33, 5 → 0.05, 100 → 1; 0.333 é exibido como 33). Backend: ./gradlew :server:test, 163 testes, 0 falhas.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Os percentuais do formulário de criar mês passaram a ser inteiros de 0 a 100, digitados num novo componente CampoPercentual (só dígitos, bloqueio acima de 100, placeholder 0 e % ao lado). A fração enviada à API é montada por texto em web/src/format/percentual.ts (33 → 0.33), sem divisão em ponto flutuante, e a soma é validada em inteiros. O pré-preenchimento mostra o percentual gravado como inteiro, arredondando frações antigas. Os campos de dinheiro já tinham a máscara em centavos da TASK-27. Teste novo em MesSumarioApiTest: 33% com restante 15,00 dá R$ 4,95. Verificado com pnpm --dir web lint, pnpm --dir web exec tsc -b, digitação real no navegador, script Node e ./gradlew :server:test (163 testes, 0 falhas). Falta o teste manual da tela completa, que depende do login do usuário.
<!-- SECTION:FINAL_SUMMARY:END -->
