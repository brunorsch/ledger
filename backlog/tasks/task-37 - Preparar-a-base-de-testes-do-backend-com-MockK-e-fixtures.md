---
id: TASK-37
title: Preparar a base de testes do backend com MockK e fixtures
status: To Do
assignee: []
created_date: '2026-12-12T00:22:15Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-36
priority: high
type: chore
ordinal: 37000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
É pré-requisito das tasks de teste por camada. Sem lib de mock e sem fixtures compartilhadas, os testes novos repetiriam a duplicação de hoje: o JSON de criação de mês com `versaoEsquema` está copiado em seis arquivos, e cada classe tem seu `criarMes` privado. Além disso, `MesService` e `LancamentoService` chamam `Instant.now()` direto, o que impede verificar `criadoEm` e `pagoEm` com valor exato num teste unitário. O padrão a seguir está na skill `escrever-testes` (TASK-36).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 MockK e springmockk estão nas dependências de teste do módulo server
- [ ] #2 Fixtures compartilhadas criam com valores padrão os objetos de domínio e os requests mais usados (mês, parâmetros de cálculo, despesa, receita, gasto fixo), e cada valor pode ser sobrescrito por parâmetro nomeado
- [ ] #3 As datas geradas pelos services podem ser fixadas em teste, sem depender do relógio real
- [ ] #4 O suporte de Testcontainers e de autenticação dos testes fica num pacote de suporte, separado das classes de teste
- [ ] #5 A suíte `./gradlew :server:test` continua verde
<!-- AC:END -->
