# API REST de Gerenciamento de Jogadores

API REST desenvolvida em Java e Spring Boot para cadastro e gerenciamento de jogadores. Cada jogador possui nome, e-mail, telefone e um codinome associado a um dos grupos disponíveis: **Vingadores** ou **Liga da Justiça**.

Os codinomes são consultados em fontes externas nos formatos JSON e XML, respectivamente. A aplicação não mantém uma cópia local dessas listas: consulta as fontes remotas durante o cadastro e quando é solicitada a alteração do grupo de um jogador.

O projeto também implementa autenticação JWT, autorização com Spring Security, paginação, cache, respostas padronizadas, logs estruturados e monitoramento.

## Funcionalidades

- Cadastro de jogadores com nome, e-mail, telefone e grupo.
- Atribuição automática de codinomes disponíveis conforme o grupo selecionado.
- Consulta de jogador por identificador.
- Listagem paginada de jogadores.
- Atualização dos dados cadastrais.
- Alteração opcional do grupo e do codinome durante a atualização.
- Remoção de jogadores.
- Consulta de codinomes em fontes externas JSON e XML.
- Prevenção de atribuição duplicada de codinomes dentro do mesmo grupo.
- Autenticação JWT e controle de acesso com Spring Security.
- Validação dos dados de entrada.
- Respostas padronizadas para operações e erros.
- Cache de consultas de jogadores com Caffeine.
- Logs estruturados, eventos de negócio e métricas de desempenho.
- Monitoramento com Spring Boot Actuator, Prometheus e Grafana.
- Coleta e consulta de logs com Grafana Alloy e Loki.
- Rastreamento distribuído com OpenTelemetry e Grafana Tempo.
- Documentação interativa com OpenAPI e Swagger UI.
- Testes automatizados com JUnit e Mockito.

## Fontes externas de codinomes

A aplicação consulta as seguintes fontes remotas:

| Grupo | Formato | Fonte |
| --- | --- | --- |
| Vingadores | JSON | [Lista de codinomes dos Vingadores](https://raw.githubusercontent.com/uolhost/test-backEnd-Java/master/referencias/vingadores.json) |
| Liga da Justiça | XML | [Lista de codinomes da Liga da Justiça](https://raw.githubusercontent.com/uolhost/test-backEnd-Java/master/referencias/liga_da_justica.xml) |

Um codinome já atribuído não é selecionado novamente para outro jogador do mesmo grupo. Se não houver codinomes disponíveis ou a fonte externa estiver indisponível, a operação de cadastro ou alteração do grupo não poderá ser concluída.

## Tecnologias

- **Linguagem:** Java 21
- **Framework:** Spring Boot 4.1
- **API REST:** Spring Web MVC e Bean Validation
- **Segurança:** Spring Security e JWT (java-jwt)
- **Persistência:** Spring Data JPA / Hibernate
- **Banco de dados:** H2 e PostgreSQL
- **Cache:** Spring Cache e Caffeine
- **Mapeamento:** MapStruct
- **Documentação:** Springdoc OpenAPI / Swagger UI
- **Métricas:** Spring Boot Actuator, Micrometer e Prometheus
- **Logs:** Logback e Logstash Logback Encoder
- **Observabilidade:** Grafana, Grafana Alloy, Loki, OpenTelemetry Collector e Tempo
- **Testes:** Spring Boot Test, JUnit e Mockito
- **Containerização:** Docker e Docker Compose
- **Build:** Maven
- **Utilitários:** Lombok

## Requisitos

- Java 21
- Maven
- Docker e Docker Compose (opcionais, para os serviços de observabilidade)
- Acesso à internet para consultar as listas externas de codinomes

## Como executar

### Configuração do ambiente

O projeto utiliza variáveis de ambiente carregadas do arquivo `.env`. O arquivo `.env.example` contém os parâmetros para os perfis `dev`, `test` e `prod`.

Na configuração padrão de desenvolvimento, a aplicação utiliza H2 em memória. As variáveis correspondentes são:

```dotenv
DEV_Database_url=jdbc:h2:mem:codinomesdb;DB_CLOSE_DELAY=-1
DEV_H2Database_User=sa
DEV_H2Database_Password=password
```

Para o perfil de produção, configure a URL, o usuário e a senha do PostgreSQL nas variáveis `PROD_Database_url`, `PROD_Postgres_User` e `PROD_Postgres_Password`.

### Execução local

1. Clone o repositório:

   ```bash
   git clone https://github.com/bispobr/java-spring-jogador.git
   ```

2. Acesse a pasta do projeto:

   ```bash
   cd java-spring-jogador
   ```

3. Crie o arquivo `.env` com base no `.env.example` e ajuste as variáveis do perfil desejado.

4. Inicie a aplicação com Maven:

   ```bash
   mvn spring-boot:run
   ```

O perfil padrão é `dev`. Para selecionar outro perfil, configure a propriedade `spring.profiles.active` conforme o ambiente.

### Execução dos serviços de observabilidade com Docker Compose

O arquivo `docker-compose.yml` inicia os serviços de observabilidade. A aplicação Spring Boot deve ser iniciada separadamente, conforme a seção anterior.

1. Configure no arquivo `.env` as variáveis `GRAFANA_ADMIN_USER` e `GRAFANA_ADMIN_PASSWORD`.
2. Inicie os serviços:

   ```bash
   docker compose up -d
   ```

3. Consulte o estado dos containers:

   ```bash
   docker compose ps
   ```

4. Para encerrar os serviços:

   ```bash
   docker compose down
   ```

## Autenticação

A API disponibiliza registro e login pelo prefixo `/auth`.

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `POST` | `/auth/register` | Registra um usuário para autenticação. |
| `POST` | `/auth/login` | Autentica o usuário e retorna um token JWT. |

### Registrar usuário

**Requisição**

```http
POST /auth/register
Content-Type: application/json
```

**Corpo**

```json
{
  "name": "Nome do usuário",
  "email": "usuario@example.com",
  "password": "senha",
  "role": "ROLE_ADMIN"
}
```

O campo `role` deve corresponder a um dos papéis definidos pela aplicação.

### Obter token JWT

**Requisição**

```http
POST /auth/login
Content-Type: application/json
```

**Corpo**

```json
{
  "email": "usuario@example.com",
  "password": "senha"
}
```

Utilize o token retornado no cabeçalho das requisições protegidas:

```http
Authorization: Bearer <token>
```

No Swagger UI, selecione **Authorize** e informe o token JWT.

## Endpoints de jogadores

As operações de gerenciamento utilizam o prefixo `/jogador` e exigem autenticação.

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `POST` | `/jogador` | Cadastra um jogador e atribui um codinome disponível. |
| `GET` | `/jogador` | Lista jogadores com paginação. |
| `GET` | `/jogador/{id}` | Consulta um jogador pelo identificador. |
| `PUT` | `/jogador/{id}` | Atualiza os dados de um jogador. |
| `DELETE` | `/jogador/remover/{id}` | Remove um jogador. |

### Cadastrar jogador

**Requisição**

```http
POST /jogador
Content-Type: application/json
Authorization: Bearer <token>
```

**Corpo**

```json
{
  "nome": "Nome do jogador",
  "email": "jogador@example.com",
  "telefone": "11999999999",
  "grupo": "VINGADORES"
}
```

Campos:

- `nome`: nome do jogador, obrigatório.
- `email`: endereço de e-mail válido.
- `telefone`: telefone do jogador, obrigatório.
- `grupo`: grupo de origem do codinome, obrigatório. Valores aceitos: `VINGADORES` ou `LIGA_DA_JUSTICA`.

O codinome é obtido automaticamente da fonte externa correspondente ao grupo e associado ao jogador. A resposta apresenta os dados do jogador, incluindo o codinome atribuído.

### Listar jogadores

```http
GET /jogador?page=0&size=10
Authorization: Bearer <token>
```

Os parâmetros `page` e `size` controlam a paginação. Os valores padrão são `0` e `10`, respectivamente.

### Consultar jogador por identificador

```http
GET /jogador/{id}
Authorization: Bearer <token>
```

Substitua `{id}` pelo identificador do jogador.

### Atualizar jogador

**Requisição**

```http
PUT /jogador/{id}?grupoLista=false
Content-Type: application/json
Authorization: Bearer <token>
```

**Corpo**

```json
{
  "nome": "Nome atualizado",
  "Email": "novo-email@example.com",
  "telefone": "11988887777",
  "grupo": "VINGADORES"
}
```

Os dados cadastrais podem ser atualizados individualmente. O parâmetro `grupoLista` controla a troca do grupo e a obtenção de um novo codinome:

- `false` (padrão): mantém o grupo e o codinome atuais.
- `true`: permite aplicar o grupo informado no corpo e buscar um codinome disponível na lista correspondente.

### Remover jogador

```http
DELETE /jogador/remover/{id}
Authorization: Bearer <token>
```

Substitua `{id}` pelo identificador do jogador que deseja remover.

## Dados retornados

A resposta de consulta de jogador inclui:

| Campo | Descrição |
| --- | --- |
| `id` | Identificador do jogador. |
| `nome` | Nome do jogador. |
| `email` | Endereço de e-mail. |
| `telefone` | Telefone de contato. |
| `codinome` | Codinome atribuído a partir da lista externa. |
| `grupo` | Grupo de origem do codinome. |
| `createdAt` | Data e hora de criação do registro. |
| `updatedAt` | Data e hora da última atualização. |

As respostas da API seguem uma estrutura padronizada, com campos para indicar sucesso, dados, erros e metadados. As listagens incluem informações de paginação.

## Documentação e monitoramento

Com os serviços em execução, os endereços locais padrão são:

| Serviço | URL |
| --- | --- |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Actuator Health | http://localhost:8080/actuator/health |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |
| Loki | http://localhost:3100 |
| Tempo | http://localhost:3200 |
| OpenTelemetry Collector (gRPC) | localhost:4317 |
| OpenTelemetry Collector (HTTP) | localhost:4318 |
| Métricas da aplicação (perfil dev) | http://localhost:8080/actuator/prometheus |

A stack de observabilidade inclui:

- **Prometheus:** coleta métricas da aplicação.
- **Grafana:** dashboards para visualização de métricas, logs e traces.
- **Grafana Alloy:** coleta e encaminha logs.
- **Loki:** armazenamento e consulta de logs.
- **OpenTelemetry Collector:** recepção e encaminhamento de telemetria.
- **Tempo:** armazenamento e consulta de traces distribuídos.

## Testes

Para executar os testes automatizados:

```bash
mvn test
```

O projeto inclui testes unitários para controller e service, utilizando JUnit, Mockito e Spring Boot Test.

## Estrutura do projeto

O código está organizado por responsabilidades, com módulos de autenticação e jogadores. Há pacotes dedicados a controladores, DTOs, entidades, repositórios, serviços, mapeadores, configurações, respostas padronizadas, exceções e componentes de observabilidade.

Na raiz também estão o arquivo Maven, configurações por perfil, variáveis de ambiente e arquivos Docker Compose e de configuração para Prometheus, Grafana, Alloy, Loki, OpenTelemetry Collector e Tempo.
