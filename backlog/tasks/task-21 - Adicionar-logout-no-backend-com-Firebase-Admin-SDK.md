---
id: TASK-21
title: Adicionar logout no backend com Firebase Admin SDK
status: Done
assignee:
  - '@brunorsch'
created_date: '2026-10-19T00:34:00Z'
updated_date: '2026-12-12T01:10:05Z'
labels:
  - auth
  - backend
dependencies:
  - TASK-20
references:
  - backlog/tasks/task-20
ordinal: 21000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Completa a integração Firebase Authentication (TASK-20): o logout é feito no cliente (signOut do SDK), mas o backend deve expor endpoint autenticado que revoga os refresh tokens do usuário via Firebase Admin SDK. Requer credenciais de service account configuráveis por env (nunca commitadas).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 POST /api/v1/logout autenticado chama revokeRefreshTokens(uid) do Admin SDK e responde 204
- [x] #2 Requisição sem token no endpoint retorna 401
- [x] #3 Credenciais do service account vêm de env var (ex.: FIREBASE_SERVICE_ACCOUNT ou GOOGLE_APPLICATION_CREDENTIALS), sem segredo commitado
- [x] #4 Teste automatizado cobre o endpoint com o Admin SDK mockado (sem depender de Firebase real)
- [x] #5 Sem a credencial configurada, a aplicação sobe, registra um aviso no log e o endpoint responde 503
- [x] #6 Ao sair, o front chama o endpoint antes do signOut, e uma falha nessa chamada não impede o logout local
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Dependência com.google.firebase:firebase-admin 9.12.0 (aprovada pelo usuário) e io.mockk:mockk 1.14.13 para testes (aprovada na TASK-36). 2. FirebaseConfig cria SessaoService com FirebaseAuth inicializado por GOOGLE_APPLICATION_CREDENTIALS, ou com nulo e um aviso no log quando a variável falta. 3. SessaoService.revogar(uid) chama revokeRefreshTokens, ou lança RevogacaoSessaoIndisponivelException (503 no ApiExceptionHandler). 4. SessaoController: POST /api/v1/logout → 204, com o uid do sub do token. 5. Front: encerrarSessao() no client e chamada no sair do useAutenticacao, ignorando falha. 6. AGENTS.md explica como montar a credencial; .gitignore ignora arquivos de service account. 7. Testes: SessaoServiceTest (MockK), SessaoApiTest (204 e 401, com FirebaseAuth mockado) e SessaoSemCredencialApiTest (503).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Decisões do usuário em 2026-12-11: aprovou o firebase-admin; credencial por GOOGLE_APPLICATION_CREDENTIALS (arquivo montado no container); sem credencial, subir e responder 503; e incluir na task a chamada do front ao sair. Limitação: revogar os refresh tokens impede renovar a sessão nos outros dispositivos, mas o ID token já emitido vale até expirar (no máximo uma hora), porque o resource server não consulta revogação. Os compose não foram alterados: montar um arquivo inexistente quebraria a subida, então a configuração fica documentada no AGENTS.md.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
O backend ganhou POST /api/v1/logout (204), que revoga os refresh tokens do usuário do token pelo Firebase Admin SDK. A credencial vem do arquivo apontado por GOOGLE_APPLICATION_CREDENTIALS. Sem ela, a aplicação sobe com um aviso no log e o endpoint responde 503. Sem token, o endpoint responde 401. O front chama o endpoint ao sair e segue com o signOut mesmo se a chamada falhar. O AGENTS.md explica como montar a credencial, e o .gitignore passou a ignorar arquivos de service account. Novas dependências: firebase-admin 9.12.0 e, nos testes, mockk 1.14.13. Testes: SessaoServiceTest, SessaoApiTest e SessaoSemCredencialApiTest. Verificado com ./gradlew :server:test (178 testes, 0 falhas), pnpm --dir web lint e pnpm --dir web exec tsc -b. Limitação: o ID token já emitido continua válido até expirar (no máximo uma hora).
<!-- SECTION:FINAL_SUMMARY:END -->
