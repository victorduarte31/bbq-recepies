# Texas BBQ API

API REST em **Java 21 + Quarkus 3** para o app Angular **Texas BBQ** (receitas, curiosidades, autenticação JWT,
persistência em PostgreSQL).

## Stack

| Camada         | Tecnologia                                            |
|----------------|-------------------------------------------------------|
| Linguagem      | Java 21 (bytecode) — roda em JDK 21/25 LTS            |
| Framework      | Quarkus 3.17.5                                        |
| ORM            | Hibernate ORM + Panache                               |
| Banco          | PostgreSQL 16                                         |
| Migrações      | Flyway                                                |
| Autenticação   | JWT (HS256, biblioteca jjwt) + BCrypt                 |
| Validação      | Hibernate Validator (Jakarta Bean Validation)         |
| Documentação   | SmallRye OpenAPI + Swagger UI                         |
| Observabilidade| Micrometer + Prometheus (`/q/metrics`) + logs JSON    |
| Rate limiting  | Filtro JAX-RS in-memory para endpoints de `/api/auth` |
| Testes         | JUnit 5 + REST Assured + Testcontainers (DevServices) |
| Build          | Maven 3.9+                                            |
| Container      | Docker multi-stage + docker-compose                   |

## Pré-requisitos

- **Java 21+** (testado com Temurin 25 LTS)
- **Maven 3.9+**
- **Docker + Docker Compose** (para subir o ambiente completo)

> **Nota Java 25:** O projeto já vem com `.mvn/jvm.config` setando `-Dnet.bytebuddy.experimental=true`, necessário para
> a versão atual do ByteBuddy aceitar Java 25 durante o build. Nada precisa ser feito — Maven aplica automaticamente.

## Como rodar

### Opção A — Docker Compose (recomendado, zero setup)

```bash
docker compose up --build
```

Sobe **Postgres** + **API**. A API fica em `http://localhost:8080` e o Postgres em `localhost:5432`.

Para subir em background:

```bash
docker compose up --build -d
docker compose logs -f api
```

Para parar e remover containers (mantendo o volume):

```bash
docker compose down
```

Para limpar tudo incluindo dados:

```bash
docker compose down -v
```

### Opção B — Quarkus Dev Mode (live-reload)

Sobe um Postgres em container (DevServices) automaticamente — útil para desenvolvimento.

```bash
# do diretório texas-bbq-api/
mvn quarkus:dev
```

Se preferir usar um Postgres já rodando, exporte as variáveis abaixo antes:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/texasbbq
export DB_USER=texasbbq
export DB_PASSWORD=texasbbq
mvn quarkus:dev
```

### Opção C — Build local + run

```bash
mvn clean package
java -jar target/quarkus-app/quarkus-run.jar
```

Requer Postgres em `localhost:5432` ou variáveis de ambiente.

### Opção D — Postgres no Docker + API rodando pelo IntelliJ (debug)

Cenário ideal para depurar: deixa o **banco** isolado no container e a **API** roda pelo IntelliJ
com breakpoints, hot-reload e step-debug.

#### 1) Suba apenas o Postgres

```bash
docker compose up -d db
docker compose logs -f db   # opcional — checa o "database system is ready to accept connections"
```

O serviço `db` expõe `localhost:5432` (user/senha/db: `texasbbq`/`texasbbq`/`texasbbq`). Para parar
só o banco: `docker compose stop db`. Para apagar os dados: `docker compose down -v`.

#### 2) Abra o projeto no IntelliJ

- **File → Open** e selecione a pasta `texas-bbq-api/` (o IntelliJ detecta o `pom.xml`).
- Aguarde o reimport do Maven.
- Confirme em **File → Project Structure → Project SDK** que está usando **JDK 21 ou 25**.

#### 3) Crie uma Run/Debug Configuration do Quarkus Dev

Há dois caminhos — escolha um:

**Caminho A — Maven Run Configuration (recomendado, não precisa de plugin extra):**

1. **Run → Edit Configurations… → + → Maven**
2. Preencha:
    - **Name:** `Quarkus Dev`
    - **Working directory:** `$ProjectFileDir$` (pasta `texas-bbq-api`)
    - **Run:** `quarkus:dev`
    - **Environment variables** (clique em *Modify options → Environment variables*):
        - `DB_URL=jdbc:postgresql://localhost:5432/texasbbq`
        - `DB_USER=texasbbq`
        - `DB_PASSWORD=texasbbq`
        - `JWT_SECRET=change-me-in-production-this-must-be-at-least-32-bytes-long-secret-key`
3. **Apply → OK**.
4. Aperte o ícone de **Debug 🐞** (não o ▶). O Quarkus Dev Mode já abre a porta de debug
   automaticamente e o IntelliJ se conecta a ela. Coloque breakpoints normalmente em
   `RecipeResource`, `AuthService`, etc.

**Caminho B — Plugin oficial do Quarkus (se você já tem instalado):**

1. **Settings → Plugins** → instale **"Quarkus Tools"** (JetBrains).
2. Com o plugin instalado, abra o `pom.xml` e clique no ícone do Quarkus na *gutter* da raiz do
   pom → **Run Quarkus Dev** ou **Debug Quarkus Dev**. As variáveis de ambiente acima podem ser
   configuradas em **Run → Edit Configurations…**.

#### 4) Verifique

- App em `http://localhost:8080`, Swagger em `http://localhost:8080/q/swagger-ui`.
- Logs aparecem no console do IntelliJ; salvar um `.java` recarrega a aplicação sem reiniciar (hot
  reload do Quarkus).
- Breakpoints param a execução normalmente.

#### 5) (Alternativa) Remote Debug em container já rodando

Se preferir manter a API no container (`docker compose up`) e ainda assim atachar o IntelliJ:

1. No `docker-compose.yml`, no serviço `api`, troque a env por:
   ```yaml
   JAVA_OPTS_APPEND: "-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"
   ```
   e exponha a porta `5005:5005` em `ports:`.
2. `docker compose up --build api`.
3. No IntelliJ: **Run → Edit Configurations… → + → Remote JVM Debug**:
    - **Host:** `localhost`
    - **Port:** `5005`
    - **Use module classpath:** o módulo `texas-bbq-api`.
4. Clique em **Debug 🐞** dessa configuração — agora os breakpoints atingem o código no container.

> Use **Opção D — Caminho A** no dia-a-dia (live-reload, mais rápido). Use **Remote Debug** só
> quando precisar reproduzir um bug no ambiente conteinerizado.

## Endpoints

Documentação interativa: **http://localhost:8080/q/swagger-ui**
Spec OpenAPI: **http://localhost:8080/q/openapi**
Health: **http://localhost:8080/q/health**
Métricas (Prometheus): **http://localhost:8080/q/metrics**

| Método | Rota                       | Auth                  | Descrição                                  |
|--------|----------------------------|-----------------------|--------------------------------------------|
| POST   | `/api/auth/register`       | público (rate-limited)| Cadastra usuário e retorna JWT             |
| POST   | `/api/auth/login`          | público (rate-limited)| Faz login e retorna JWT                    |
| GET    | `/api/auth/me`             | JWT                   | Dados do usuário autenticado               |
| GET    | `/api/recipes`             | público               | Lista receitas **paginadas** (`page/size`) |
| GET    | `/api/recipes/{id}`        | público               | Detalhe                                    |
| POST   | `/api/recipes`             | JWT                   | Cria receita (autor = JWT)                 |
| PUT    | `/api/recipes/{id}`        | JWT (autor/admin)     | Atualiza                                   |
| DELETE | `/api/recipes/{id}`        | JWT (autor/admin)     | Remove                                     |
| POST   | `/api/recipes/{id}/like`   | JWT                   | Toggle de like (idempotente em estado)     |
| GET    | `/api/curiosities`         | público               | Lista curiosidades                         |
| GET    | `/api/curiosities/{id}`    | público               | Detalhe                                    |
| POST   | `/api/curiosities`         | JWT (admin/pitmaster) | Cria                                       |
| DELETE | `/api/curiosities/{id}`    | JWT (admin)           | Remove                                     |

### Paginação de receitas

`GET /api/recipes` aceita os parâmetros:

| Param  | Default  | Aceito         | Descrição                                        |
|--------|----------|----------------|--------------------------------------------------|
| `sort` | `recent` | `recent\|likes`| Ordenação (mais recentes ou mais curtidas)       |
| `page` | `0`      | `>= 0`         | Página 0-based                                   |
| `size` | `20`     | `1..100`       | Tamanho da página (clamped a 100 no servidor)    |

Resposta (envelope `PageResponse`):

```json
{
  "items": [ /* RecipeDto[] */ ],
  "page": 0,
  "size": 20,
  "total": 137
}
```

### Usuários de demonstração (seed automático)

| E-mail            | Senha        | Role      |
|-------------------|--------------|-----------|
| chef@bbq.tex      | churrasco123 | PITMASTER |
| visitante@bbq.tex | 123456       | USER      |

Para desabilitar o seed em produção: `APP_SEED_ENABLED=false`.

## Variáveis de ambiente

| Variável                | Default                                                          | Descrição                                              |
|-------------------------|------------------------------------------------------------------|--------------------------------------------------------|
| `DB_URL`                | `jdbc:postgresql://localhost:5432/texasbbq`                      | JDBC URL (não é lido em `%test` — usa Testcontainers)  |
| `DB_USER`               | `texasbbq`                                                       | Usuário do banco                                       |
| `DB_PASSWORD`           | `texasbbq`                                                       | Senha do banco                                         |
| `JWT_SECRET`            | placeholder dev — **obrigatório em prod (≥ 32 bytes)**           | Segredo HS256; validado no startup (ver abaixo)        |
| `JWT_ISSUER`            | `texas-bbq-api`                                                  | Issuer do token                                        |
| `JWT_TTL_SECONDS`       | `604800` (7 dias)                                                | Tempo de vida do token                                 |
| `APP_SEED_ENABLED`      | `true`                                                           | Seed automático de demo (desligado em `%test`)         |
| `AUTH_RATE_LIMIT_MAX`   | `10`                                                             | Tentativas máximas em `/api/auth/{login,register}`     |
| `AUTH_RATE_LIMIT_WINDOW`| `60`                                                             | Janela em segundos para o limite acima                 |

## Integração com o front Angular

O `environment.ts` do Angular aponta para `/api`. Para usar a API real (em vez dos mocks), em
`texas-bbq/src/environments/environment.ts`:

```ts
export const environment = {
    production: false,
    useMocks: false,                       // <- desabilita o interceptor mock
    apiBaseUrl: 'http://localhost:8080/api',
    appName: 'Texas BBQ',
};
```

CORS já está liberado para `http://localhost:4200`.

## Testando rapidamente (curl)

```bash
# 1) login e exporta o token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"chef@bbq.tex","password":"churrasco123"}' | jq -r .token)

# 2) listar receitas (página 0, 5 por página, ordenadas por likes)
curl -s "http://localhost:8080/api/recipes?sort=likes&page=0&size=5" | jq

# 3) criar receita
RECIPE_ID=$(curl -s -X POST http://localhost:8080/api/recipes \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Teste","description":"...","cut":"Picanha","method":"grilled","difficulty":"easy","prepTimeMin":10,"cookTimeMin":30,"servings":4,"ingredients":["sal"],"steps":["asse"],"tags":["teste"]}' \
  | jq -r .id)

# 4) toggle like (chame duas vezes para voltar ao estado original)
curl -s -X POST "http://localhost:8080/api/recipes/$RECIPE_ID/like" \
  -H "Authorization: Bearer $TOKEN" | jq '{id, likes}'

# 5) métricas Prometheus
curl -s http://localhost:8080/q/metrics | head -20
```

## Estrutura do projeto

```
texas-bbq-api/
├── docker-compose.yml
├── Dockerfile
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/texasbbq/
    │   │   ├── auth/        # JWT, BCrypt, login, register, /me, rate-limit filter
    │   │   ├── user/        # Entidade User, Role, Repository
    │   │   ├── recipe/      # Receitas: entity (com comportamento), DTOs, service, resource
    │   │   ├── curiosity/   # Curiosidades
    │   │   ├── common/      # ErrorResponse, PageResponse, exception mappers
    │   │   └── config/      # OpenAPI, Bootstrap (seed), JwtSecretValidator
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/
    │           ├── V1__init.sql           # schema
    │           ├── V2__seed.sql           # curiosidades
    │           └── V3__recipe_likes.sql   # tabela de likes
    └── test/
        └── java/com/texasbbq/
            ├── auth/AuthResourceTest.java     # register, login, conflito, 401
            └── recipe/RecipeResourceTest.java # paginação, CRUD, toggle like, autorização
```

## Observabilidade

| Endpoint       | Descrição                                                       |
|----------------|-----------------------------------------------------------------|
| `/q/health`    | Healthchecks SmallRye (liveness + readiness)                    |
| `/q/metrics`   | Métricas no formato Prometheus (Micrometer)                     |
| `/q/swagger-ui`| Documentação interativa                                         |
| `/q/openapi`   | Spec OpenAPI                                                    |

- Em **produção** (`%prod`), logs do console saem em **JSON** (`quarkus.log.console.json=true`)
  para fácil ingestão por Loki/ELK/Datadog/etc.
- Em dev/test, logs continuam em texto humano.
- Métricas HTTP padrão (latência, taxa, status) já vêm habilitadas via
  `quarkus.micrometer.binder.http-server.enabled=true`.

## Segurança

### Validação do `JWT_SECRET` no startup

`JwtSecretValidator` é invocado no `StartupEvent`:

- Em `LaunchMode.NORMAL` (jar/native em produção): **falha o startup** se o secret for o placeholder
  de dev **ou** tiver menos de 32 bytes.
- Em dev/test: apenas registra um warning. Comportamento intencional para não atrapalhar o fluxo
  local.

### Rate limiting em `/api/auth`

`AuthRateLimitFilter` aplica uma sliding window in-memory por IP em `/api/auth/login` e
`/api/auth/register`. Resposta ao estourar o limite: **HTTP 429** com `ErrorResponse`.

Configurável por `AUTH_RATE_LIMIT_MAX` e `AUTH_RATE_LIMIT_WINDOW` (segundos). Em `%test` o limite
é elevado para `1000` para não atrapalhar a suíte.

> **Limitação conhecida:** a contagem é **por instância da aplicação**. Em deploy multi-réplica,
> migrar para um store compartilhado (Redis, Bucket4j com backend distribuído) — não é necessário
> para o escopo atual.

Como testar o limite manualmente:

```bash
# dispara 12 requests; a partir da 11ª deve retornar 429
for i in $(seq 1 12); do
  curl -s -o /dev/null -w "%{http_code}\n" -X POST http://localhost:8080/api/auth/login \
    -H 'Content-Type: application/json' \
    -d '{"email":"naoexiste@bbq.tex","password":"x"}'
done
```

### Outras notas para produção

- **Troque `JWT_SECRET`** por um segredo aleatório de ≥ 32 bytes (`openssl rand -base64 48`).
- Desabilite o seed (`APP_SEED_ENABLED=false`) ou apague os usuários demo.
- Restrinja `quarkus.http.cors.origins` ao domínio real do front.
- Habilite HTTPS via proxy reverso (nginx, Traefik) e configure `X-Forwarded-For` para que o
  rate-limiter veja o IP real do cliente.
- O `GenericMapper` em `ExceptionMappers` mascara stacktraces; verifique se logs com stacktraces
  estão indo apenas para o sink interno (não para o cliente).

## Build & testes

```bash
mvn clean package         # compila + empacota (skip tests)
mvn quarkus:dev           # dev mode com live-reload (DevServices sobe Postgres)
mvn verify                # roda testes de integração (requer Docker)
mvn package -Pnative      # binário nativo via GraalVM (opcional)
```

### Suíte de testes

A suíte cobre o golden path:

- `AuthResourceTest` — register, login, `/me`, conflito 409, credenciais inválidas (401).
- `RecipeResourceTest` — listagem paginada, CRUD completo, toggle like, autorização de
  não-autor (401).

**Pré-requisito:** **Docker rodando**. O perfil `%test` desabilita a URL fixa do datasource e
delega a infra ao **Quarkus DevServices** + **Testcontainers**, que sobem um Postgres efêmero,
aplicam o Flyway e o destroem ao fim da suíte. Não é necessário banco local.

Para rodar uma classe específica:

```bash
mvn verify -Dit.test=RecipeResourceTest      # IT (failsafe)
mvn test    -Dtest=AuthResourceTest          # unit (surefire)
```

> Se o ambiente não tiver Docker, os testes que sobem DevServices falharão no bootstrap. Nesse
> caso, exporte `DB_URL/DB_USER/DB_PASSWORD` apontando para um Postgres já existente **antes**
> do `mvn verify` (mas o ideal é rodar a suíte com Docker disponível).
