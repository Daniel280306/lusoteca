# LusoTeca

Projeto de Construção de Sistemas de Software (2026/2027), fase 2. O enunciado é a base para o desenvolvimento; este repositório é só o ponto de partida.

## O que é preciso

- JDK 17 ou superior
- Docker (com o `docker compose`)
- Python, para instalar o [pre-commit](https://pre-commit.com)

No Windows, corram os scripts `.sh` no Git Bash ou no WSL.

## Como correr

```bash
./setup.sh
./mvnw test
./run.sh
```

A API fica em `http://localhost:8080` e o Swagger em `http://localhost:8080/swagger-ui.html`.
Para trabalhar sem Docker há um perfil com H2 em memória, com consola em `http://localhost:8080/h2-console`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

## Organização

```
src/main/java/pt/ul/fc/css/lusoteca/
    presentation/   controladores REST e o tratamento de erros
    business/
        handlers/   um por caso de uso (regras de negócio)
        services/   fachada -> delimita a transação, delega no handler e converte para DTO
        dto/        Data Transfer Object
        entity/     modelo de domínio
        exception/  exceções de negócio
    dataaccess/     repositórios Spring Data
    config/         configuração (Swagger)
src/main/resources/
    application.properties      PostgreSQL
    application-h2.properties   H2
    data.sql                    dados de teste
src/test/           testes
docs/               diagramas, modelo de domínio e decisões de projeto (se quiserem)
```

As classes `Example*` são para apagar ou renomear. Os nomes das classes, dos métodos e dos endpoints são decididos por vocês.

Ponham o número do cenário do enunciado no nome de cada teste (por exemplo `t13_reservarTituloSemExemplaresDisponiveisERejeitado`), para se perceber o que está coberto.

## Como o código está dividido

As regras de negócio ficam nos handlers e o `CriarExemploHandler` mostra o padrão: recusa o pedido com uma `BusinessRuleException`, que o `RestExceptionHandler` traduz em 409. Uma operação recusada por violar uma regra de negócio nunca deve responder 500. Casos de uso sem regras, como listar, podem ficar só no service.

O service: abre a transação, delega no handler e converte para DTO, sem regras próprias. Como a transação começa aí, um caso de uso que escreve tem de ser um método de service e não uma sequência de chamadas feita pelo controller: `servicoA.x()` seguido de `servicoB.y()` são duas transações, e se o `y` falhar o `x` já ficou gravado. Levantar um exemplar toca na reserva, no exemplar, no aluguer e no limite do sócio, e é um método só.

O controller não vê entidades. A API comunica por DTOs, e os dois sentidos são classes diferentes: o `ExampleRequestDto` entra validado e sem `id`, porque quem cria não escolhe a chave, e o `ExampleResponseDto` sai.

A autenticação é *mock* nesta fase: o cliente diz quem é num cabeçalho (`X-User`) e a aplicação acredita. Façam isso passar por um único ponto, para a troca por um sistema real não obrigar a mexer em todos os controladores.

## O que muda desde a fase 1

Já não há `schema.sql` nem `ConnectionManager`. O esquema é gerado a partir das anotações JPA (`spring.jpa.hibernate.ddl-auto=create-drop`) e o acesso aos dados é feito por repositórios Spring Data, por isso os nomes das tabelas e das colunas são os que resultarem do vosso mapeamento. O `data.sql` continua lá, mas agora é carregado pelo Spring depois de o Hibernate criar as tabelas.

Cuidado com um pormenor do `data.sql`: o Spring recusa um script vazio e a aplicação nem arranca. Enquanto não tiverem os primeiros `INSERT`, deixem lá a instrução que vem no template.

Nesta fase podem, e devem, usar JPA, injeção de dependências, controladores e `@SpringBootTest`.

## Antes de começarem a escrever código

O modelo de domínio é o essencial desta fase. Modelem as relações como associações (`@ManyToOne`, `@OneToMany`), com a cardinalidade e a direção certas, e não como campos `Long` com o id da outra tabela. As hierarquias de títulos (jogo, filme, livro) e de utilizadores (sócio, funcionário) precisam de uma estratégia de herança JPA, e têm de saber justificar a que escolherem.

Não se esqueçam de que um título não se aluga; o que se aluga é um exemplar. Uma reserva sobre um título tem de se converter num aluguer de um exemplar concreto.

Pensem cedo na concorrência, que é difícil de emendar depois. Dois sócios não podem ficar com o último exemplar disponível do mesmo título. O `ExampleEntity` tem um `@Version` (bloqueio otimista) e o `RestExceptionHandler` mostra onde apanhar o conflito; a política é escolha vossa.

## Entrega

```bash
git tag fase2
git push origin fase2
```
