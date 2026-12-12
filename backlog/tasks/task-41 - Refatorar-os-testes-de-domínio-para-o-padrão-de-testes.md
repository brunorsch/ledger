---
id: TASK-41
title: Refatorar os testes de domínio para o padrão de testes
status: To Do
assignee: []
created_date: '2026-12-12T00:22:26Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
priority: medium
type: chore
ordinal: 41000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Os testes de domínio (`Dinheiro`, `DistribuicaoSobras`, `Sumario`, `Lancamento`, `GastoFixo`, `Mes`) já são unitários, mas fogem do padrão da skill `escrever-testes`. Os nomes não seguem um formato, os comentários `// AC #n` ligam o teste a uma task em vez de descrever o comportamento, e laços `for` percorrem cenários no lugar de testes parametrizados, então uma falha não diz qual cenário quebrou. Além disso, os parâmetros de cálculo são montados de novo em cada arquivo. As TASK-28, TASK-31 e TASK-32 mudam regras do domínio: se alguma estiver em andamento, combine a ordem com o usuário para evitar conflito.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Há uma classe de teste por classe de domínio, com o mesmo nome (por exemplo, `MesValidacaoTest` vira `MesTest`)
- [ ] #2 Os testes seguem o formato `deve<Resultado>Quando<Condicao>` e são agrupados por método com `@Nested`
- [ ] #3 Os cenários em laço viram `@ParameterizedTest`, e cada cenário aparece com nome próprio no relatório
- [ ] #4 Nenhum teste tem comentário que referencia critérios de aceite de tasks
- [ ] #5 Parâmetros de cálculo e lançamentos vêm das fixtures compartilhadas
- [ ] #6 Os exemplos numéricos do documento do projeto (restante 1.193,08 e 7.872,34) continuam como casos de teste explícitos
- [ ] #7 A cobertura de linhas do pacote domain não cai
<!-- AC:END -->
