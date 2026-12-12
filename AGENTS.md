# Ledger: instruções para agentes de desenvolvimento

## Contexto

App web de controle financeiro pessoal, centrado no mês. Substitui uma planilha. As tasks vivem no Backlog.md, no diretório `backlog/` deste repositório, e são consultadas pela CLI `backlog`. Os documentos de requisitos ficam no vault de planejamento (Obsidian), em `~/Documents/Obsidian/Projetos/Projetos/Ledger/`, e são do domain expert: nunca os altere.

## Estrutura

```
ledger/
├── web/          # React + Vite + TypeScript (pnpm)
├── server/      # Spring Boot, Kotlin, Spring Data JDBC, PostgreSQL, Flyway
├── compose.yml   # PostgreSQL local (porta 65432)
└── settings.gradle.kts, build.gradle.kts, gradlew
```

Gradle multiprojeto (módulos `web` e `server`). O artefato final é um único JAR: o backend serve o front, e a API fica sob `/api`.

## Comandos

- Banco local: `docker compose up -d` (para zerar os dados: `docker compose down -v`)
- Backend: `SPRING_PROFILES_ACTIVE=local ./gradlew :server:bootRun`
- Testes do backend: `./gradlew :server:test`
- Front em desenvolvimento: `cd web && pnpm dev` (proxy de `/api` para o backend)
- Build do front: `./gradlew :web:pnpmBuild`
- JAR final: `./gradlew :server:bootJar`
- Imagem Docker de dev: `./gradlew :server:jibDev -PviteModo=development` (gera `ledger-server:dev` e carrega no daemon local)
- Imagem Docker de prod: `./gradlew :server:jibProd -PjibRegistro=ghcr.io/brunorsch` (publica no registry)
- Tar das imagens (sem Docker local): `./gradlew :server:jibDevTar -PviteModo=development` e `./gradlew :server:jibProdTar`
- Stack em Docker (dev): `docker compose -f compose.docker.yml up -d` (app + postgres próprios, app em http://localhost:9100)
- Stack de produção: `docker compose -f compose.prod.yml up -d`, com `DB_URL`, `DB_USER` e `DB_PASSWORD` no arquivo `.env` local (não versionado)

## Imagens Docker

A imagem é gerada pelo Jib a partir do módulo `server`, já com o frontend embutido
(`/app/resources/static`) e a API em `/app`.

- Dev: base `eclipse-temurin:25-jre-noble`, tem shell e roda como root, para depurar.
- Prod: base `gcr.io/distroless/java25-debian13:nonroot`, sem shell, roda como usuário não-root.
- A imagem de dev sai na arquitetura da máquina; a de prod sai em `linux/amd64`.
- Nenhuma das imagens fixa perfil nem credencial: o banco vem sempre de `DB_URL`,
  `DB_USER` e `DB_PASSWORD` do ambiente.
- O `local` profile não funciona dentro do container: ele aponta para `localhost:65432`.
- O logout revoga as sessões no Firebase com o Admin SDK, que lê o arquivo JSON do service
  account apontado por `GOOGLE_APPLICATION_CREDENTIALS`. Monte o arquivo no container só
  para leitura (por exemplo, em `/run/secrets/firebase-admin.json`) e aponte a variável
  para esse caminho. Sem a variável, a aplicação sobe e o `POST /api/v1/logout` responde 503.

O `compose.docker.yml` é autossuficiente (app + postgres) e usa a rede externa `proxy`,
criada na máquina para o nginx alcançar a aplicação por `http://app:9100`:

```bash
docker network create proxy   # só se ainda não existir
docker compose -f compose.docker.yml up -d
```

## Regras de código

- Código limpo, legível por humanos e sem abstração especulativa. Faça só o que a task pede.
- O código limpo também deve ser considerado para testes. Evitando duplicações, usando nomes claros, setup/teardown, etc.
- Domínio puro: o cálculo do sumário e da distribuição das sobras não depende do Spring.
- Dinheiro: tipo `Dinheiro` (value class sobre `BigDecimal`, escala 2), `NUMERIC(14,2)` no banco. Nunca `Double` ou `Float`. Um único modo de arredondamento, aplicado no domínio (o banco não arredonda). A API envia e recebe valores como string. Reservas = restante − essenciais − lazer.
- Persistência: Spring Data JDBC, sem JPA/Hibernate. Domínio imutável (`data class` e `copy`). Agregados pequenos, com referência entre agregados por id (`AggregateReference`). Telas de leitura usam SQL ou projeção, sem montar agregados.
- Schema só por migração Flyway em `server/src/main/resources/db/migration` (`V<n>__descricao.sql`). Nunca edite uma migração já aplicada: crie outra.
- Toda tabela de dados do usuário tem `usuario_id`.
- IDs internos de banco são `bigint` (identity) e nunca saem do backend. Entidades expostas ao front têm `id_publico` UUID, único e gerado pela aplicação, usado em rotas e payloads da API; chaves estrangeiras referenciam o id interno.
- O snapshot de parâmetros de cada mês tem `versao_esquema`.
- O passado não muda: cada mês guarda seus lançamentos concretos, o modelo de gastos fixos só gera cópias quando um mês é criado, e os parâmetros ficam gravados no mês na criação.
- Não monte pilha de observabilidade além do que a task pedir.
- Utilizar métodos de classes ao invés de funções top-level quando o comportamento estiver relacionado a uma classe específica. Funções top-level são permitidas para utilitários gerais, mas evite criar funções globais desnecessárias.
- Criar uma classe por arquivo, com o mesmo nome do arquivo. Evitar arquivos com múltiplas classes, exceto para classes internas ou pequenas classes auxiliares.
- Mapeamentos de domínio para DTO usam o método `fromDomain` no companion object. Não usar `de` como nome de método de conversão.
- O código deve ser escrito com a terminologia em português, exceto quando se tratar de nomenclatura padrão de mercado. 
- Ex: Packages `domain`, `controller`, `repository`, `service`, `dto`, `exception`, `config`, etc. podem ser mantidos em inglês
- Sufixo de classes como `Controller`, `Repository`, `Service`, `DTO`, `Exception` podem ser mantidos em inglês 
- Terminologia em inglês que são padrão como `get`, `set`, `unwrap`, `toString`, `equals`, `hashCode`, `compareTo`, `copy`, etc. podem ser mantidos em inglês
- Separação de testes em Arrange, Act e Assert, mas sem explicitar com comentários. Deixando uma linha em branco para separar cada etapa.
- Evitar comentários inúteis no código. Documentar só apenas o que for interessante documentar, como lógicas muito complexas ou decisões que não ficam claras só de ler o código.

## Frontend

- React com TypeScript estrito e pnpm.
- A config do Firebase é embutida no build: `web/.env` (dev, local) e `web/.env.production` (prod, não versionado). `jibProd`/`bootJar` usam o modo production automaticamente; `jibDev` exige `-PviteModo=development`.
- Não faz conta de dinheiro: recebe strings da API e só formata para exibição em BRL.
- Sem testes de frontend por enquanto. Não instale Vitest.
- Utilizar Tailwind para estilização.
- Utilizar Zustand para estado global.
- Componentizar sempre que alguma parte da tela for reutilizável. 
- Quebrar em subcomponentes menores telas muito complexas.
- Novas libs ainda não instaladas são bem vindas, mas deve ser aprovada pelo usuário.

## Testes

O padrão completo, com exemplos, está na skill `escrever-testes` (`.claude/skills/escrever-testes/SKILL.md`). Em resumo:

- Cada critério de aceite da task é coberto por pelo menos um teste automatizado.
- Cada regra é testada na camada mais baixa onde mora: domínio em unitário puro, services em unitário com MockK, controllers em `@WebMvcTest` com `@MockkBean`, repositórios em `@DataJdbcTest`.
- Integração ponta a ponta (`@SpringBootTest`) só para o caminho feliz de cada endpoint e o isolamento entre usuários.
- Banco sempre PostgreSQL real (Testcontainers), nunca banco em memória.
- Uma classe de teste por classe de produção, no mesmo pacote, com `@Nested` por método público e nomes no formato `deve<Resultado>Quando<Condicao>`.
- Dados de teste vêm das fixtures compartilhadas, com valores padrão fixos.
- Compare valores monetários com `compareTo` (`isEqualByComparingTo`), não com `equals`.

## Fluxo de trabalho

1. Uma task por sessão. Leia a task e as tasks de que ela depende.
2. Antes de codar, mostre um plano curto (arquivos e abordagem) e espere aprovação.
3. Implemente só o escopo da task. O que está em "fora do escopo" não se faz.
4. Rode os testes até passarem e informe o comando usado.
5. Siga `backlog instructions task-execution` e `backlog instructions task-finalization`, atualize o status da task e faça um commit por task, citando o id dela.
6. Diante de ambiguidade ou decisão de negócio, pare e pergunte. Não decida.
7. Antes de commitar, pare e pergunte. O usuário precisa revisar todo código gerado antes do commit.

## Segurança

- Não commite segredos. Em produção a conexão vem de variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`). As credenciais `ledger/ledger` valem só no ambiente local.
- Dados são financeiros: não registre valores nem dados pessoais em log.

## Glossário

gasto, receita, restante, a pagar, essenciais, lazer, reservas, mês (projetado, aberto ou fechado). 
Idioma dos identificadores no código: português.

<!-- BACKLOG.MD GUIDELINES START -->
<!-- backlog.md-instructions-version: 1.53.0 -->
<CRITICAL_INSTRUCTION>

## Backlog.md Workflow

This project uses Backlog.md for task and project management.

**At the beginning of each conversation in this project, run `backlog instructions overview` before answering or taking action. Re-read it only if you have not read it yet in the current conversation.**

Use the overview to decide whether to search, read, create, or update Backlog tasks.

Before task lifecycle actions, read the matching detailed guide:
- `backlog instructions task-creation` before creating or splitting tasks
- `backlog instructions task-execution` before planning, changing status or assignee, adding a plan or implementation notes, or implementing task work
- `backlog instructions task-finalization` before checking acceptance criteria, writing final summaries, or moving tasks to terminal statuses

Use `backlog <command> --help` before running unfamiliar commands. Help shows options, fields, and examples.

Do not edit Backlog task, draft, document, decision, or milestone markdown files directly. Use the `backlog` CLI so metadata, relationships, and history stay consistent.

</CRITICAL_INSTRUCTION>
<!-- BACKLOG.MD GUIDELINES END -->
