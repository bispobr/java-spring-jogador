# API REST comsumo dados externos

## Descrição
## Visão Geral

Esta API permite o cadastro e o gerenciamento de jogadores, com suporte às operações de criação, consulta, atualização e remoção de registros. Os dados dos jogadores são armazenados em um banco de dados em memória.

Os codinomes utilizados pela aplicação são obtidos a partir de duas fontes de dados remotas, disponibilizadas nos formatos **XML** e **JSON**.

> **Importante:** Os codinomes não devem ser armazenados localmente. A aplicação deve obtê-los diretamente das URLs fornecidas sempre que necessário.


---

## 📝 Funcionalidades


* **Gerenciamento de jogadores**

    * Cadastrar, consultar, atualizar e remover jogadores (CRUD).
    * Armazenar os seguintes dados:

        * Nome (obrigatório)
        * E-mail (obrigatório)
        * Telefone (opcional)
    * Persistir os registros em um banco de dados em memória.
    * Suportar paginação na listagem de jogadores.

* **Gerenciamento de codinomes**

    * Obter os codinomes exclusivamente de arquivos remotos nos formatos **XML** e **JSON**.
    * Não armazenar codinomes localmente (arquivos, classes ou banco de dados).
    * Garantir que um codinome seja atribuído a apenas um jogador dentro da sua lista de origem.

* **Consulta de jogadores**

    * Listar os jogadores com as seguintes informações:

        * Nome
        * E-mail
        * Telefone
        * Codinome atribuído
        * Lista de origem do codinome (**Vingadores** ou **Liga da Justiça**).


* **Segurança e controle de acesso**

    * Autenticação via JWT.
    * Endpoints protegidos com Spring Security e controle de acesso baseado em papéis (RBAC).
    * Auditoria automática e rastreabilidade de operações sensíveis.

* **Observabilidade e monitoramento**

    * Logs estruturados em JSON.
    * Métricas com Spring Boot Actuator.
    * Integração com Prometheus e dashboards no Grafana.

* **Arquitetura e desenvolvimento**

    * Padronização das respostas da API (`success`, `data`, `errors` e `meta`).
    * Mapeamento entre DTOs e entidades com MapStruct.
    * Redução de código repetitivo com Lombok.
    * Suporte aos perfis `dev`, `test` e `prod`.
    * Configuração de CORS por ambiente.

* **Qualidade e entrega**

    * Testes unitários com JUnit 5 e Mockito.
    * Documentação da API com Swagger/OpenAPI.
    * Containerização com Docker e Docker Compose.



---

## 🛠️ Tecnologias

- Java 21 + Spring Boot
- Spring Security + JWT
- H2 Database
- MapStruct
- Lombok
- Actuator
- Spring Boot Actuator / Micrometer
- Grafana
- Prometheus
- Logback + logstash-logback-encoder
- Swagger / OpenAPI
- Docker
- Maven
- OpenTelemetry
- OpenTelemetry Collector
- Grafana Alloy
- Grafana Loki
- Grafana Tempo
- Docker / Docker Compose


---

## 📦 Requisitos

- Java 21
- Maven
- PostgreSQL
- Docker(opcional)

---

## ▶️ Como Executar

## Executando o Projeto (Sem docker)

1. Clone o repositório:
```bash
git https://github.com/bispobr/Java-spring-jogador.git
```
2. Configure o arquivo **.env** com as credenciais do seu ambiente.
3. Execute a aplicação

---

## Executando com Docker (Opcional)

1. Gere a imagem Docker e inicie o container:

```bash
docker compose up --build
```

## Executando com Docker (Opcional- sem observabilidade)

1. Construa o projeto


2. Gere a Imagem Docker, com o Docker  instalado execute:


```bash
docker build -t jogadores . 
```

3. Execute o Container

```bash
docker run -p 8080:8080 jogadores
```
---

## Acessando a API (Localmente)

- **Base URL:** http://localhost:8080
- **Documentação (Swagger):**  http://localhost:8080/swagger-ui/index.html#/
- **Health Check (Actuator):**  http://localhost:8080/actuator/health
- **Grafana :**  http://localhost:3000
- usuario: admin
- senha: admin
- **Prometheus :**  http://localhost:9090
- prometheus da aplicação: http://localhost:8080/actuator/prometheus — profile dev
- Loki: http://localhost:3100
- Tempo: http://localhost:3200
- OpenTelemetry Collector: localhost:4317 / localhost:4318

---

## Endpoints da API

### 🔑 Autenticação

1. Registrar Usuário

```http
POST /auth/register
Content-Type: application/json
```

Body

```http
{
  "name": "string",
  "email": "string",
  "password": "string",
  "role": "ROLE_ADMIN"
}
```

---

1. Obter Token JWT

```http
POST /auth/login
Content-Type: application/json
```

Body

```http
{
 "email": "string",
  "password": "string"
}
```

---

1. **Usar token no Swagger**
2. Clique em Authorize
3. informe o token obtido

---

### jogador Controller

#### **jogador Controller**

1. **Cadastrar Jogador**

```http request
POST /jogador 
Content-Type: application/json
```

**Body**

```http request
{
  "nome": "string",
  "email": "string",
  "telefone": "string",
  "grupo": "VINGADORES"
}
```
| Parâmetro | Tipo       | Descrição                           |
|:----------| :--------- | :---------------------------------- |
| `nome`    | `String` |   Nome do Jogador(**Obrigatório**)
| `email`     | `String` |   email do Jogador(**Obrigatório**) 
| `telefone`    | `String` |   telefone do Jogador(**Obrigatório**)
| `grupo`     | `String` |   grupo do codinome(**Obrigatório**) (VINGADORES ou LIGA_DA_JUSTICA)


2. **Listar Jogadores**: Retorna a lista de jogadores com paginação

```http request
GET /jogador?page=0&size=10 
```

3. **Buscar Jogadore por id **: Retorna o jogador especificado

```http request
GET /jogador/{id}
```


4. **Atualizar dados jogador** pode-se escolher atualizar o grupoLista

```http request
PUT /jogador/4?grupoLista=false
Content-Type: application/json
```

**Body:**
```http request
{
  "nome": "string",
  "Email": "string",
  "telefone": "string",
  "grupo": "VINGADORES"
}
```

4. **Remover Jogador**

```http request
DELETE /jogador/{id}
```


