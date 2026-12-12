---
id: TASK-39
title: Criar testes de controller com @WebMvcTest
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-12-12T00:22:16Z'
updated_date: '2026-12-12T16:52:17Z'
labels:
  - testes
  - backend
dependencies:
  - TASK-37
priority: medium
type: task
ordinal: 39000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Hoje validação de entrada, códigos de status, mapeamento de exceções pelo `ApiExceptionHandler` e serialização de `Dinheiro` como string só são testados ponta a ponta. Como no `PautaControllerTest` do sicredi-sessao-votacao, esses cenários cabem em testes de fatia, rápidos e sem banco, com os services mockados.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Cada controller tem sua classe de teste `@WebMvcTest`, com os services mockados por `@MockkBean`
- [x] #2 Cada campo obrigatório ou validado dos requests tem teste de 400 (corpo vazio, campo nulo, valor inválido)
- [x] #3 Cada exceção mapeada no `ApiExceptionHandler` tem teste do status e da mensagem devolvidos
- [x] #4 Valores monetários entram e saem como string no JSON
- [x] #5 Requisição sem token retorna 401
- [x] #6 Nomes, fixtures e estrutura seguem a skill `escrever-testes`
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Base suporte/SuporteControllerTest: importa SegurancaConfig e SegurancaTesteConfig, injeta MockMvc e JsonMapper e mocka UsuarioAutenticadoService (o ApiExceptionHandler depende dele). 2. Uma classe @WebMvcTest por controller em controller/ (Mes, Lancamento, GastoFixo, Sessao, Ping), com @MockkBean nos services e um @Nested por endpoint. 3. Corpos inválidos (vazio, campo ausente, nulo, malformado, enum inválido, dinheiro negativo ou não numérico, data inválida) em @ParameterizedTest com JSON literal. 4. Cada exceção do ApiExceptionHandler com status e mensagem: as de recurso nos controllers; 500 com correlationId, 401 de usuário inexistente e 404 de rota em exception/ApiExceptionHandlerTest. 5. Dinheiro entra como string (conferido no request capturado) e sai como string. 6. 401 sem token. 7. Skill escrever-testes atualizada para usar a base.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Exceções do ApiExceptionHandler e onde estão testadas: MesNaoEncontrado (Mes e Lancamento), LancamentoNaoEncontrado (Lancamento), GastoFixoNaoEncontrado (GastoFixo), MesJaExiste (Mes), Validacao (Mes e Lancamento), RevogacaoSessaoIndisponivel (Sessao), HttpMessageNotReadable e TypeMismatch (corpo inválido e id que não é UUID), UsuarioNaoEncontrado, NoResourceFound e erro interno 500 (ApiExceptionHandlerTest). O valor negativo no JSON, que não cabia no teste de service, responde 400 nos três controllers com dinheiro.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Cada controller tem teste de fatia @WebMvcTest, sem banco e com os services mockados por @MockkBean: MesControllerTest, LancamentoControllerTest, GastoFixoControllerTest, SessaoControllerTest e PingControllerTest, sobre a base suporte/SuporteControllerTest. Os corpos inválidos de cada endpoint ficam em testes parametrizados que exigem 400 sem chamar o service. Cada exceção do ApiExceptionHandler tem teste de status e mensagem, e os tratamentos transversais (500 com correlationId, 401 de usuário inexistente, 404 de rota) estão no ApiExceptionHandlerTest. Valores monetários são conferidos como string na entrada e na saída, e cada recurso tem teste de 401 sem token. A skill escrever-testes passou a usar a base no exemplo. Verificado com ./gradlew :server:test (297 testes, 0 falhas; 68 novos).
<!-- SECTION:FINAL_SUMMARY:END -->
