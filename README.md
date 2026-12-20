# Controle Financeiro — Java 21

API REST de controle financeiro pessoal construída com **Java 21**, **Spring Boot 3**,
**PostgreSQL**, **Flyway**, **Docker** e **GitHub Actions**.

O projeto gerencia contas, categorias, receitas, despesas, orçamentos mensais por
categoria e um dashboard com o resumo do mês.

## Funcionalidades

- CRUD de contas com saldo inicial e saldo atual calculado
- CRUD de categorias de receita e despesa
- CRUD de transações com filtros por período, tipo, conta, categoria e status de pagamento
- Paginação e ordenação de transações
- Orçamentos mensais com gasto, restante, percentual utilizado e alerta de estouro
- Dashboard mensal com receitas, despesas, saldo do mês, saldo das contas e totais por categoria
- Validação de dados e respostas de erro padronizadas
- Migrações de banco com Flyway
- Documentação OpenAPI/Swagger
- Health check com Spring Boot Actuator
- Testes unitários e de integração
- CI no GitHub Actions com Java 21

## Stack

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 3.4 | API REST, injeção de dependência e Actuator |
| Spring Data JPA / Hibernate | Persistência |
| PostgreSQL 16 | Banco de dados |
| Flyway | Migrações versionadas |
| Bean Validation | Validação de entrada |
| springdoc-openapi | Swagger UI |
| JUnit 5 + Mockito + MockMvc | Testes |
| Docker / Docker Compose | Execução local |
| GitHub Actions | Integração contínua |

## Arquitetura

```text
src/main/java/br/com/mamede/financeiro
├── api            Controllers REST, DTOs e tratamento de erros
├── config         Configurações (OpenAPI)
├── domain         Entidades JPA e enums
├── exception      Exceções de negócio
├── repository     Spring Data JPA
└── service        Regras de negócio
```

Decisões importantes:

- Valores monetários usam `BigDecimal`, nunca `double`.
- O saldo da conta é calculado a partir do saldo inicial e das transações pagas,
  evitando divergência entre saldo armazenado e lançamentos.
- Transações não pagas entram na listagem e nos filtros, mas não afetam saldo,
  orçamento nem dashboard.
- A categoria precisa ter o mesmo tipo da transação (receita com receita,
  despesa com despesa).
- Orçamentos só existem para categorias de despesa, um por categoria e mês.

## Como executar

### Com Docker Compose (recomendado)

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080` e o Swagger em
`http://localhost:8080/swagger-ui.html`.

### Local, com PostgreSQL já rodando

```bash
export DB_URL=jdbc:postgresql://localhost:5432/financeiro
export DB_USERNAME=financeiro
export DB_PASSWORD=financeiro
./mvnw spring-boot:run
```

### Testes

```bash
./mvnw verify
```

Os testes usam H2 em modo compatível com PostgreSQL e executam as mesmas
migrações Flyway da aplicação.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/contas` | Lista contas com saldo atual |
| POST | `/api/contas` | Cria conta |
| GET | `/api/contas/{id}` | Busca conta |
| PUT | `/api/contas/{id}` | Atualiza conta |
| DELETE | `/api/contas/{id}` | Exclui conta sem transações |
| GET | `/api/categorias?tipo=DESPESA` | Lista categorias, com filtro opcional |
| POST | `/api/categorias` | Cria categoria |
| GET | `/api/categorias/{id}` | Busca categoria |
| PUT | `/api/categorias/{id}` | Atualiza categoria |
| DELETE | `/api/categorias/{id}` | Exclui categoria sem uso |
| GET | `/api/transacoes` | Lista com filtros e paginação |
| POST | `/api/transacoes` | Cria transação |
| GET | `/api/transacoes/{id}` | Busca transação |
| PUT | `/api/transacoes/{id}` | Atualiza transação |
| DELETE | `/api/transacoes/{id}` | Exclui transação |
| GET | `/api/orcamentos?ano=2026&mes=12` | Orçamentos do mês com execução |
| POST | `/api/orcamentos` | Cria orçamento |
| GET | `/api/orcamentos/{id}` | Busca orçamento |
| PUT | `/api/orcamentos/{id}` | Atualiza orçamento |
| DELETE | `/api/orcamentos/{id}` | Exclui orçamento |
| GET | `/api/dashboard/resumo?ano=2026&mes=12` | Resumo financeiro do mês |
| GET | `/actuator/health` | Health check |

Filtros de transações: `inicio`, `fim`, `tipo`, `contaId`, `categoriaId`, `paga`,
além de `page`, `size` e `sort` do Spring Data.

## Exemplo de uso

```bash
# 1. Conta
curl -X POST http://localhost:8080/api/contas \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Conta principal","tipo":"CORRENTE","saldoInicial":1000.00}'

# 2. Categorias
curl -X POST http://localhost:8080/api/categorias \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Salário","tipo":"RECEITA"}'

curl -X POST http://localhost:8080/api/categorias \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Mercado","tipo":"DESPESA"}'

# 3. Transações (ajuste os IDs retornados)
curl -X POST http://localhost:8080/api/transacoes \
  -H 'Content-Type: application/json' \
  -d '{"descricao":"Salário","valor":8000.00,"tipo":"RECEITA","data":"2026-12-05","contaId":1,"categoriaId":1}'

curl -X POST http://localhost:8080/api/transacoes \
  -H 'Content-Type: application/json' \
  -d '{"descricao":"Compra semanal","valor":600.00,"tipo":"DESPESA","data":"2026-12-10","contaId":1,"categoriaId":2}'

# 4. Orçamento e dashboard
curl -X POST http://localhost:8080/api/orcamentos \
  -H 'Content-Type: application/json' \
  -d '{"categoriaId":2,"ano":2026,"mes":12,"limite":1000.00}'

curl 'http://localhost:8080/api/dashboard/resumo?ano=2026&mes=12'
```

## Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/financeiro` | URL JDBC |
| `DB_USERNAME` | `financeiro` | Usuário do banco |
| `DB_PASSWORD` | `financeiro` | Senha do banco |
| `SERVER_PORT` | `8080` | Porta HTTP |

## Roadmap

- Autenticação JWT com usuários e dados isolados por usuário
- Transações recorrentes e parceladas
- Transferências entre contas
- Importação de extrato OFX/CSV
- Metas de economia
- Relatórios anuais e exportação

## Licença

MIT. Veja o arquivo [LICENSE](LICENSE).
