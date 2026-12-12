---
id: TASK-37
title: Preparar a base de testes do backend com MockK e fixtures
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:15Z'
updated_date: '2026-12-12T01:39:22Z'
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
- [x] #1 MockK e springmockk estão nas dependências de teste do módulo server
- [x] #2 Fixtures compartilhadas criam com valores padrão os objetos de domínio e os requests mais usados (mês, parâmetros de cálculo, despesa, receita, gasto fixo), e cada valor pode ser sobrescrito por parâmetro nomeado
- [x] #3 As datas geradas pelos services podem ser fixadas em teste, sem depender do relógio real
- [x] #4 O suporte de Testcontainers e de autenticação dos testes fica num pacote de suporte, separado das classes de teste
- [x] #5 A suíte `./gradlew :server:test` continua verde
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. build.gradle.kts: springmockk 5.0.1 e spring-boot-starter-security-oauth2-resource-server-test (necessário para @WebMvcTest com segurança no Boot 4); mockk já entrou na TASK-21. 2. Bean Clock (RelogioConfig, systemUTC) injetado em MesService e LancamentoService no lugar de Instant.now(). 3. Pacote de teste suporte/: SuportePostgres, SegurancaTesteConfig, TokenTestes e a extensão comAutorizacao, cada um no seu arquivo; imports ajustados nas classes de teste. 4. Pacote fixture/: ParametrosCalculoFixture, MesFixture, LancamentoFixture, GastoFixoFixture e RelogioFixture, com valores padrão fixos sobrescrevíveis por parâmetro nomeado. 5. LancamentoServiceTest com um teste que fixa o relógio, provando AC #3 (a TASK-38 completa a classe). 6. Skill escrever-testes atualizada com as fixtures reais.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Descoberto na TASK-36 (2026-12-11), validado num rascunho descartado: no Spring Boot 4 a fatia @WebMvcTest só configura o Spring Security com a dependência de teste org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test, e precisa de @Import(SegurancaConfig::class, SegurancaTesteConfig::class). springmockk 5.0.1 é compatível com Spring 7. @DataJdbcTest precisa de @AutoConfigureTestDatabase(replace = NONE) e @ImportAutoConfiguration(JacksonAutoConfiguration::class), porque o JdbcConfig depende do JsonMapper. O mockk 1.14.13 já entrou na TASK-21.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
A base de testes do backend está pronta. Entraram springmockk 5.0.1 e spring-boot-starter-security-oauth2-resource-server-test, este necessário para a fatia @WebMvcTest com segurança no Spring Boot 4; o mockk já tinha entrado na TASK-21. MesService e LancamentoService recebem um Clock (bean em RelogioConfig, systemUTC) no lugar de Instant.now(), e o LancamentoServiceTest confere o pagoEm exato com RelogioFixture. O suporte de Testcontainers e autenticação foi para o pacote suporte/, um arquivo por classe. As fixtures de parâmetros de cálculo, mês, lançamentos, gasto fixo e relógio estão em fixture/. A skill escrever-testes foi alinhada às fixtures reais. A eliminação dos JSONs duplicados nos ApiTests fica para a TASK-42. Verificado com ./gradlew :server:test (179 testes, 0 falhas).
<!-- SECTION:FINAL_SUMMARY:END -->
