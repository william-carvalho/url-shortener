# Encurtador de URLs (Spring Boot 3, Java 21)

Sistema de encurtamento de links com métricas, seguindo DDD/Clean Architecture em camadas (`domain`, `application`, `interfaces`, `infrastructure`). Contêinerizado com Docker Compose e Traefik como reverse proxy.

## Principais funcionalidades
- Criar links curtos (`POST /api/shorten`)
- Redirecionar automaticamente por domínio/path (`GET /{shortCode}`)
- Listar e excluir links (`GET/DELETE /api/links`)
- Métricas de cliques com IP, user-agent e timestamp
- Observabilidade via Actuator e documentação automática via Swagger UI (`/swagger-ui.html`)

## Estrutura rápida
- `domain`: entidades JPA `ShortUrl`, `AccessLog`
- `application`: regras de negócio em `ShortUrlService`, gerador de código curto
- `infrastructure`: repositórios JPA, propriedades (`shortener.base-url`, `code-length`)
- `interfaces`: controllers REST, DTOs e tratamento de erros

## Executar local
```bash
mvn spring-boot:run
```
- Variáveis úteis: `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`, `SHORTENER_BASE_URL`.
- Perfil de testes usa H2 (`src/test/resources/application-test.yml`).

## Testes
```bash
mvn test
```
Cobrem serviço (regras de geração, métricas) e camada HTTP (MockMvc para criar/listar/deletar/redirecionar).

## Docker/Traefik
```bash
docker compose up --build
```
- Serviços: `app` (Spring Boot), `db` (Postgres), `traefik`.
- Acesse via `http://short.local` (adicione `127.0.0.1 short.local` ao `/etc/hosts` ou equivalente).
- Dashboard Traefik: `http://localhost:8081`.

## Endpoints (payloads)
- `POST /api/shorten` → `{"url":"https://exemplo.com"}` → retorna `short_url`, `original_url`, `clicks`
- `GET /{shortCode}` → 302 para URL original + registra clique/IP/UA
- `GET /api/links` → lista links com métricas
- `DELETE /api/links/{shortCode}` → remove link

## Observações de design
- Geração de código usa alfanumérico seguro (`ShortCodeGenerator`) com tentativa de colisão controlada.
- Métricas persistidas em `AccessLog` + contador no `ShortUrl`.
- Respostas e validações seguem contrato do desafio (snake_case nos campos JSON).
