# Comanda API

API REST desenvolvida com Spring Boot para gerenciamento de clientes, produtos e pedidos, simulando o funcionamento de uma comanda ou sistema de pedidos.

O projeto foi desenvolvido com foco em boas práticas de backend, incluindo:

- Arquitetura em camadas
- DTOs
- MapStruct
- Tratamento de exceções
- Paginação
- Autenticação com JWT
- Controle de acesso com Spring Security
- Persistência com JPA / Hibernate
- Banco de dados PostgreSQL
- Ambiente com Docker

## Tecnologias Utilizadas

```
- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- JWT (Auth0 java-jwt)
- MapStruct
- Lombok
- PostgreSQL
- Docker
- PgAdmin
```

## Arquitetura do Projeto

O projeto segue uma arquitetura em camadas, separando responsabilidades entre domínio, aplicação e infraestrutura.

```
Controller

Service

Repository

Database
```

Fluxo de dados:

```
Request ->
Controller ->
DTO ->
Mapper ->
Entity -?
Service (regras de negócio) ->
Repository ->
Database
```
```
Resposta:

Database
↓
Entity
↓
Mapper
↓
DTO
↓
Controller
↓
Response
```
```

## Estrutura do Projeto


src/main/java/com/jota/studies/Comanda_API
│
├── controller
│   ├── AuthController
│   └── PedidoController
│
├── dto
│   ├── PedidoDTO
│   ├── LoginResponseDTO
│   ├── RegisterDTO
│   └── UserDTO
│
├── entity
│   ├── Cliente
│   ├── Produto
│   ├── Pedido
│   ├── ItemPedido
│   └── User
│
├── exception
│   └── (Custom exceptions da aplicação)
│
├── mapper
│   ├── ClienteMapper
│   ├── PedidoMapper
│   └── ProdutoMapper
│
├── repository
│   ├── ClienteRepository
│   ├── PedidoRepository
│   ├── ProdutoRepository
│   └── UserRepository
│
├── security
│   ├── SecurityConfig
│   └── SecurityFilter
│
├── service
│   ├── PedidoService
│   └── TokenService
│
└── ComandaApiApplication
```

```

## Modelagem do Domínio

### Cliente
- `id`
- `nome`
- `email`
- `telefone`
- `endereco`

**Relacionamento:** Cliente `1 : N` Pedido

### Produto
- `id`
- `nome`
- `descricao`
- `preco`
- `estoque`
- `ativo`

### Pedido
- `id`
- `cliente`
- `data`
- `status`
- `valorTotal`

**Relacionamentos:** Pedido `1 : N` ItemPedido

### ItemPedido
- `id`
- `pedido`
- `produto`
- `quantidade`
- `precoUnitario`
- `subtotal`

### StatusPedido (Enum)
- `CRIADO`
- `PAGO`
- `PREPARANDO`
- `ENVIADO`
- `ENTREGUE`
- `CANCELADO`

## Regras de Negócio

### Pedido
- Pedido inicia com status `CRIADO`
- Não pode pagar pedido vazio
- Não pode alterar após `ENVIADO`
- Não pode cancelar após `ENTREGUE`
- Valor total calculado automaticamente

### Produto
- Produto precisa estar ativo
- Produto precisa ter estoque disponível

### ItemPedido
- Quantidade > 0
- `subtotal = preço * quantidade`

## Paginação

A API utiliza paginação nativa do Spring. Exemplo de endpoint:


GET /pedidos?clienteId=1&page=0&size=10


Resposta:

json
Page<PedidoDTO>
```

## Autenticação e Segurança

O projeto utiliza **JWT** (JSON Web Token) para autenticação.

Fluxo de autenticação:

```
Login
    ↓
AuthController
    ↓
AuthenticationManager
    ↓
Spring Security valida usuário
    ↓
TokenService gera JWT
    ↓
Cliente recebe token
```

Requisições autenticadas devem enviar o token no cabeçalho:

```
Authorization: Bearer TOKEN
```

O token é validado pelo `SecurityFilter`.

### Roles do Sistema

O sistema utiliza controle de acesso baseado em roles:

- `ADMIN` → pode gerenciar produtos
- `FUNCIONARIO` → pode gerenciar pedidos
- `CLIENTE` → pode consultar pedidos

## Configuração de Ambiente (.env)

Crie um arquivo `.env` na raiz do projeto com as seguintes variáveis:

```env
POSTGRES_DB=comanda
POSTGRES_USER=raiz
POSTGRES_PASSWORD=jotadocapa14

DB_URL=jdbc:postgresql://postgres:5432/comanda
DB_USER=raiz
DB_PASSWORD=jotadocapa14

PGADMIN_DEFAULT_EMAIL=admin@admin.com
PGADMIN_DEFAULT_PASSWORD=admin

JWT_SECRET=alrra762
```

## Docker Compose

O projeto possui ambiente com **PostgreSQL** e **PgAdmin**. O arquivo `docker-compose.yml` define os serviços:

- `postgres`
- `pgadmin`

### Iniciando o Banco de Dados

```bash
docker compose up -d
```

### Acessando o PgAdmin

- URL: [http://localhost:5050](http://localhost:5050)
- Login: `admin@admin.com`
- Senha: `admin`

Adicionar servidor no PgAdmin:
- Host: `postgres`
- Port: `5432`
- User: `raiz`
- Password: `jotadocapa14`

## Configuração do Spring Boot

### application.properties

```properties
spring.application.name=Comanda-API

spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

api.security.token.secret=${JWT_SECRET:exemplo}

spring.docker.compose.executable=/usr/bin/docker
spring.docker.compose.enabled=false

spring.profiles.active=dev
```

### Ambiente de Desenvolvimento (application-dev.properties)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/comanda
spring.datasource.username=raiz
spring.datasource.password=jotadocapa14

api.security.token.secret=${JWT_SECRET}

spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

### Ambiente de Produção (application-prod.properties)

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
```

## Executando o Projeto

1. **Criar arquivo `.env`** com as variáveis de ambiente.
2. **Subir banco com Docker**:
   ```bash
   docker compose up -d
   ```
3. **Rodar aplicação**:
   ```bash
   mvn spring-boot:run
   ```
   ou
   ```bash
   ./mvnw spring-boot:run
   ```

## Exemplos de Endpoints

| Método | Endpoint                    | Descrição                |
|--------|-----------------------------|--------------------------|
| POST   | `/pedidos`                  | Criar pedido             |
| POST   | `/pedidos/{id}/itens`       | Adicionar item           |
| POST   | `/pedidos/{id}/pagar`       | Pagar pedido             |
| POST   | `/pedidos/{id}/cancelar`    | Cancelar pedido          |
| GET    | `/pedidos/{id}`             | Buscar pedido por ID     |
| GET    | `/pedidos?clienteId=1`      | Listar pedidos por cliente |

## Observação de Segurança

O arquivo `.env` **não deve ser commitado** no repositório. Adicione ao `.gitignore`:

```
.env
```

## Autor

**João Rangel**

Projeto desenvolvido para estudo de:

- Arquitetura de APIs
- Spring Security
- JWT
- Boas práticas de backend
- Modelagem de domínio
