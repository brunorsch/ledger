---
id: TASK-37
title: Preparar a base de testes do backend com MockK e fixtures
status: To Do
assignee: []
created_date: '2026-12-12T00:22:15Z'
updated_date: '2026-12-12T01:35:21Z'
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Descoberto na TASK-36 (2026-12-11), validado num rascunho descartado: no Spring Boot 4 a fatia @WebMvcTest só configura o Spring Security com a dependência de teste org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test, e precisa de @Import(SegurancaConfig::class, SegurancaTesteConfig::class). springmockk 5.0.1 é compatível com Spring 7. @DataJdbcTest precisa de @AutoConfigureTestDatabase(replace = NONE) e @ImportAutoConfiguration(JacksonAutoConfiguration::class), porque o JdbcConfig depende do JsonMapper. O mockk 1.14.13 já entrou na TASK-21.
<!-- SECTION:NOTES:END -->
