# Pontoeiro

Projeto de Construção de Sistemas de Software (2026/2027), fase 1. O enunciado deve ser utilizado com o base para o desenvolvimento; este repositório é só o ponto de partida.

## O que é preciso

- JDK 17 ou superior
- Docker (com o `docker compose`)
- Python, para instalar o [pre-commit](https://pre-commit.com)

No Windows, corram os scripts `.sh` no Git Bash ou no WSL.

## Como correr

```bash
./setup.sh      # só uma vez: instala os hooks de pre-commit
./mvnw test     # corre os testes (usam H2, não precisam do Docker)
./run.sh        # compila e arranca a aplicação e o PostgreSQL em Docker
```

O `run.sh` recria a base de dados de cada vez que arranca, a partir do `schema.sql` e do `data.sql`. O PostgreSQL fica disponível em `localhost:5432` (base de dados `testdb`, utilizador `postgres`, password `admin`), por isso também podem levantar só a base de dados com `docker compose up pgserver` e correr a aplicação no IDE.

## Organização

```
src/main/java/pt/ul/fc/css/pontoeiro/
    business/       transaction scripts e exceções de negócio
    dataaccess/     row data gateways, ConnectionManager e exceções
    client/         SimpleClient, o main da aplicação
src/main/resources/
    schema.sql      criação das tabelas
    data.sql        dados de teste
src/test/           testes
```

As classes `Example*` são para apagar ou renomear. Os nomes das classes e dos métodos são decididos por vocês.

Ponham o número do cenário do enunciado no nome de cada teste (por exemplo `t14_resgateSuperiorAoSaldoERejeitado`), para se perceber o que está coberto.

## Sobre o Spring Boot

O projeto já vem configurado como aplicação Spring Boot porque vai ser preciso nas fases seguintes, mas na fase 1 o Spring só arranca a aplicação. Não usem JPA (`@Entity`, repositórios), controladores, injeção de dependências nem `@SpringBootTest`: a lógica de negócio é Java simples e o acesso à base de dados é feito por JDBC, com ligações pedidas ao `ConnectionManager`.

## Entrega

```bash
git tag fase1
git push origin fase1
```
