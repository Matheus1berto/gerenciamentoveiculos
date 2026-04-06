# Veículos API — Desafio Tinnova

API REST para gerenciamento de veículos com autenticação JWT, controle de acesso por perfil, cache Redis para cotação USD/BRL e testes automatizados.

## Stack

| Tecnologia | Versão |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 |
| Spring Security | 5.x |
| JJWT | 0.11.5 |
| MapStruct | 1.5.5.Final |
| SpringDoc OpenAPI | 1.7.0 |
| PostgreSQL | 16 |
| Redis | 7 |
| Testcontainers | 1.19.8 |
| JaCoCo | 0.8.11 |

## Pré-requisitos

- Java 11+
- Maven 3.9+
- Docker + Docker Compose

## Execução

### Com Docker (app + banco + redis)

```bash
docker-compose up -d --build
```

### Local (app fora do container)

```bash
docker-compose up -d postgres redis
mvn spring-boot:run
```

## Documentação

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Autenticação e autorização

- `POST /auth/login` é público e retorna JWT.
- Endpoints de veículos exigem autenticação.
- Perfis:
  - `USER`: apenas GET.
  - `ADMIN`: GET/POST/PUT/PATCH/DELETE.

### Comportamento de segurança padronizado

- Sem token/sem autenticação: **401 Unauthorized**
- Sem permissão (role insuficiente): **403 Forbidden**

## Endpoints principais

| Método | Endpoint | Acesso |
|---|---|---|
| POST | `/auth/login` | Público |
| GET | `/veiculos` | USER, ADMIN |
| GET | `/veiculos/{id}` | USER, ADMIN |
| GET | `/veiculos/relatorios/por-marca` | USER, ADMIN |
| POST | `/veiculos` | ADMIN |
| PUT | `/veiculos/{id}` | ADMIN |
| PATCH | `/veiculos/{id}` | ADMIN |
| DELETE | `/veiculos/{id}` | ADMIN |

### Filtros em `GET /veiculos`

- `marca`
- `ano`
- `cor`
- `minPreco` (BRL)
- `maxPreco` (BRL)

Suporte a paginação e ordenação via `Pageable`.

## Regras de negócio

- Soft delete em veículo (`ativo = false`).
- Preço armazenado em USD no banco.
- Entrada de preço em BRL convertida para USD.
- Cotação USD/BRL:
  - principal: AwesomeAPI
  - fallback: Frankfurter
- Cotação com cache Redis.

## Credenciais padrão

| Perfil | Email | Senha |
|---|---|---|
| ADMIN | admin@tinnova.com | admin123 |
| USER | user@tinnova.com | user123 |

## Testes e cobertura

```bash
mvn test
mvn verify
```

O `mvn verify` aplica regra mínima de cobertura de instruções (75%) com foco em código de negócio (DTOs/entidades e classe bootstrap foram excluídos da checagem por serem essencialmente boilerplate).
