# LusoTeca

[![build](https://github.com/Daniel280306/lusoteca/actions/workflows/build.yml/badge.svg)](https://github.com/Daniel280306/lusoteca/actions/workflows/build.yml)

Sistema de gestão de uma rede de clubes de leitura (aluguer, reserva e devolução de exemplares), com um programa de pontos externo (Pontoeiro).

Projeto académico da cadeira de **Construção de Sistemas de Software** da Licenciatura em Tecnologias de Informação, Faculdade de Ciências da Universidade de Lisboa (2026/27). Versão final (fase 3): API REST, interface web dos sócios, aplicação JavaFX dos funcionários e integração tolerante a falhas com o Pontoeiro.

**Stack:** Java 17 · Spring Boot · Spring Data JPA · PostgreSQL · Thymeleaf · JavaFX · Docker Compose · JUnit · Swagger/OpenAPI

▶️ **Vídeo de demonstração:** https://youtu.be/kZftrk0J8i8

## Equipa (grupo 11)

- Miguel Sousa
- Daniel Santos
- Rodrigo Malato

## Componentes

| Componente | Onde está | Como corre | Endereço |
|---|---|---|---|
| Backend LusoTeca (API REST) | `src/` | Docker | http://localhost:8080/api (Swagger em http://localhost:8080/swagger-ui.html) |
| Interface web dos sócios (Thymeleaf) | `src/` (mesma aplicação do backend) | Docker | http://localhost:8080/web/login |
| Backend Pontoeiro (API REST) | `pontoeiro/` | Docker | http://localhost:8081/api (Swagger em http://localhost:8081/swagger-ui.html) |
| Aplicação dos funcionários (JavaFX) | `javafx/` | Localmente, com Maven | janela "LusoTeca · Funcionários" |

São 4 contentores, arrancados por um único `docker-compose.yml`: a LusoTeca e a sua base de dados (`lusoteca`, `pgserver`) e o Pontoeiro e a sua base de dados (`pontoeiro`, `pontoeiro-db`). A LusoTeca só fala com o Pontoeiro pela API REST dele e nunca acede à base de dados do Pontoeiro.

## O que é preciso

- Docker, com o `docker compose`
- JDK 17 ou superior (para a aplicação JavaFX; o Maven vem no projeto, pelo `mvnw`)
- Para desenvolver: Python, para instalar o [pre-commit](https://pre-commit.com) com `./setup.sh`

No Windows, corram os comandos no Git Bash ou no WSL.

## Como correr

### 1. Backends e interface web (Docker)

Na pasta do repositório:

```bash
./run.sh
```

O `run.sh` faz `docker compose down -v` e depois `docker compose up --build`, por isso as bases de dados são sempre recriadas a partir dos dados de teste. Esperem até aparecer `Started LusoTecaApplication`. Para libertar o terminal e deixar os contentores a correr, carreguem em `d`; para os parar mais tarde, `docker compose down`.

### 2. Aplicação JavaFX (local)

Com os contentores a correr, noutro terminal:

```bash
cd javafx
../mvnw javafx:run
```

A aplicação liga-se à API em `http://localhost:8080`. Para outro endereço: `../mvnw javafx:run -Dlusoteca.url=http://outro-endereco:8080`.

### 3. Testes

```bash
./mvnw test              # LusoTeca
cd pontoeiro && ./mvnw test   # Pontoeiro
```

Os testes correm sem Docker: a LusoTeca usa H2 em memória e, nos testes, o Pontoeiro aponta para um endereço sem nada à escuta, como se estivesse desligado.

## Dados de teste

O login é *mock* (decisão 19): qualquer palavra-passe é aceite, só se verifica se o email é de um funcionário (JavaFX) ou de um sócio (web).

| Quem | Email | Onde entra |
|---|---|---|
| Funcionária, LusoTeca Lisboa | `eva.rocha@lusoteca.pt` | JavaFX |
| Funcionário, LusoTeca Porto | `filipe.nunes@lusoteca.pt` | JavaFX |
| Sócia (BASE) | `ana.silva@exemplo.pt` | Web |
| Sócio (PLUS) | `bruno.costa@exemplo.pt` | Web |
| Sócia (BASE) | `carla.mendes@exemplo.pt` | Web |
| Sócio (PLUS) | `diogo.ferreira@exemplo.pt` | Web |

Os quatro sócios também existem no Pontoeiro, identificados pelo mesmo email.

### Pontoeiro desligado (passo D5 do vídeo)

Com tudo a correr:

```bash
docker compose stop pontoeiro    # desliga só o Pontoeiro
# ... fazer uma devolução dentro do prazo na web: conclui-se na mesma ...
docker compose start pontoeiro   # volta a ligar; os pontos pendentes são enviados em poucos segundos
```

## Casos de uso implementados

O vídeo está em: https://youtu.be/kZftrk0J8i8

| UC | Interface | Descrição | Minuto do vídeo |
|---|---|---|---|
| A | JavaFX | Login do funcionário | 0:00 |
| B | JavaFX | Registar um clube | 0:33 |
| C | JavaFX | Listar os clubes | 0:15 |
| D | JavaFX | Detalhes de um clube (exemplares e estado de cada um) | 0:24 |
| K | JavaFX | Listar os utilizadores (filtro por tipo e pesquisa) | 1:00 |
| L | JavaFX | Detalhes de um utilizador (histórico de alugueres, saldo e escalão) | 1:05 (saldo atualizado: 2:45) |
| M | Web | Login do sócio | 1:09 |
| N | Web | Listar os clubes | 1:24 |
| O | Web | Catálogo disponível num clube | 1:27 |
| R | Web | Levantar um exemplar, com ou sem reserva | 1:35 (com reserva) e 1:53 (sem reserva) |
| S | Web | Devolver um exemplar | 2:25, 3:10 e 4:00 |
| T | Web | Detalhes do sócio (histórico, saldo e escalão) | 2:05 |
| U | Pontoeiro | API REST: registar membro, atribuir pontos, consultar saldo e escalão | 2:25 (saldo e escalão vindos do Pontoeiro) |
| V | LusoTeca | Pontos na devolução dentro do prazo | 2:25 (10 pontos), 3:10 (fora do prazo, sem pontos) e 4:00–5:10 (Pontoeiro desligado) |

| Passo do guião | Minuto do vídeo |
|---|---|
| D1. JavaFX: login e casos de uso | 0:00 |
| D2. Web: login, levantamento e restantes casos de uso | 1:09 |
| D3. Devolução dentro do prazo: saldo e escalão na web e no JavaFX | 2:20 |
| D4. Devolução fora do prazo: sem pontos | 3:10 |
| D5. Pontoeiro desligado: a devolução conclui-se e os pontos chegam uma única vez | 3:25 |

## Organização

```
src/main/java/pt/ul/fc/css/lusoteca/
    presentation/       controladores REST e tratamento de erros
        web/            controlador da interface web (Thymeleaf)
    business/
        handlers/       regras de negócio, um por caso de uso
        services/       fachada: transação, delegação no handler, conversão para DTO
        dto/            Data Transfer Objects
        entity/         modelo de domínio (inclui RegraPontos e PedidoPontoeiro)
        exception/      exceções de negócio
    integration/        cliente REST do Pontoeiro
    dataaccess/         repositórios Spring Data
    config/             configuração (Swagger, RestTemplate)
src/main/resources/
    templates/          páginas Thymeleaf
    static/css/         estilos da web
    data.sql            dados de teste
pontoeiro/              o Pontoeiro (fase 1) com a nova API REST
javafx/                 aplicação JavaFX dos funcionários (projeto Maven próprio)
    src/main/java/.../javafx/
        api/            ApiClient: o único sítio que faz pedidos HTTP à LusoTeca
        model/          DataModel (estado partilhado) e os registos que vêm da API
        controller/     um controller por ecrã
    src/main/resources/.../javafx/view/   os ecrãs, em FXML
docs/                   decisões de projeto (docs/decisoes.md) e API (docs/api.md)
```

## Decisões principais

Estão em `docs/decisoes.md` (fase 3: decisões 12 a 19) e a API em `docs/api.md`. Em resumo:

- **A aplicação JavaFX é só um cliente da API REST.** Não acede à base de dados; segue MVC, com os ecrãs em FXML, um controller por ecrã e um `DataModel` que guarda o estado e é o único que usa o `ApiClient`. Depois do login, todos os pedidos levam o id do funcionário no cabeçalho `X-User`.
- **A web usa os mesmos services que a API REST**, e o sócio que entrou fica na sessão HTTP.
- **Tolerância a falhas (decisão 15).** A devolução grava, na mesma transação, um pedido pendente ao Pontoeiro (padrão *outbox*). O pedido é enviado logo a seguir e, se o Pontoeiro não responder, uma tarefa periódica volta a tentar até ele confirmar. A devolução nunca falha por o Pontoeiro estar desligado.
- **Idempotência (decisão 14).** Cada atribuição leva como referência externa o id do aluguer, e o Pontoeiro tem uma restrição de unicidade sobre (membro, referência). Um pedido repetido não cria pontos novos.
- **Os pontos são dados (decisão 17).** Os pontos e a validade de cada evento estão na tabela `regra_pontos`; mudar os valores ou acrescentar um evento não mexe no código. A LusoTeca não calcula pontos, só os copia da regra.
