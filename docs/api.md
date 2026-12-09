# API REST

Todos os caminhos começam por `/api`. Os pedidos e as respostas são JSON. A documentação interativa está no Swagger (`/swagger-ui.html`).

## Endpoints

| Caso de uso | Método e caminho | Corpo do pedido | Resposta |
|---|---|---|---|
| A. Registar clube | `POST /api/clubes` | nome, morada, latitude, longitude, horário | `201` com o clube |
| B. Listar clubes | `GET /api/clubes` | — | `200` com a lista |
| C. Detalhes de um clube | `GET /api/clubes/{id}` | — | `200` com o clube e os seus exemplares |
| D. Adicionar título | `POST /api/titulos/jogos` | nome, editora, ano, mín. e máx. de jogadores, duração média | `201` com o título |
| | `POST /api/titulos/filmes` | nome, editora, ano, duração, classificação etária | `201` com o título |
| | `POST /api/titulos/livros` | nome, editora, ano, ISBN, autor | `201` com o título |
| E. Adicionar exemplar | `POST /api/clubes/{id}/exemplares` | id do título, código de barras | `201` com o exemplar |
| F. Listar títulos | `GET /api/titulos?clube={id}&tipo={JOGO\|FILME\|LIVRO}&disponivel=true` | — | `200` com a lista |
| G. Alterar estado de um exemplar | `PATCH /api/exemplares/{id}/estado` | novo estado | `200` com o exemplar |
| H. Registar restauro | `POST /api/exemplares/{id}/restauros` | descrição, custo | `201` com o restauro |
| I. Registar utilizador | `POST /api/utilizadores/socios` | nome, email, subscrição | `201` com o utilizador |
| | `POST /api/utilizadores/funcionarios` | nome, email, id do clube | `201` com o utilizador |
| J. Listar utilizadores | `GET /api/utilizadores` | — | `200` com a lista |
| K. Detalhes de um utilizador | `GET /api/utilizadores/{id}` | — | `200` com o utilizador |
| Histórico de um sócio (T19) | `GET /api/utilizadores/{id}/alugueres` | — | `200` com os alugueres, incluindo os devolvidos |
| L. Reservar título num clube | `POST /api/reservas` | id do título, id do clube | `201` com a reserva e o exemplar retido |
| M. Cancelar reserva | `POST /api/reservas/{id}/cancelamento` | — | `200` com a reserva |
| N. Levantar exemplar | `POST /api/alugueres` | id da reserva **ou** código de barras | `201` com o aluguer |
| O. Devolver exemplar | `POST /api/alugueres/{id}/devolucao` | — | `200` com o aluguer, a data de devolução e se foi fora do prazo |

Os filtros do F são todos opcionais e podem ser combinados.

### Fase 3

| Para quê | Método e caminho | Corpo do pedido | Resposta |
|---|---|---|---|
| Login do funcionário (JavaFX, UC A) | `POST /api/sessoes/funcionarios` | email, palavra-passe | `200` com o funcionário; `404` se não há nenhum funcionário com esse email |
| Saldo e escalão de um sócio (UC L e T) | `GET /api/utilizadores/{id}/pontos` | — | `200` com o saldo e o escalão, ou com a indicação de que o Pontoeiro está indisponível; `404` se o utilizador não existe; `409` se não é sócio |

- **Login.** A autenticação é *mock*: qualquer palavra-passe é aceite, só se verifica se o email é de um funcionário (decisão 19). A resposta traz o id, que o JavaFX passa a enviar no cabeçalho `X-User`. O login dos sócios é feito na interface web, que chama o service diretamente, por isso não tem endpoint.
- **Pontos.** A LusoTeca não guarda o saldo nem o escalão: pede-os ao Pontoeiro pelo email do sócio, com a data de hoje (decisão 18). Exige o cabeçalho `X-User`, porque o Pontoeiro regista o autor de cada consulta (o email de quem faz o pedido). Se o Pontoeiro não responder, a resposta continua a ser `200`, mas indica que o saldo está indisponível, para o ecrã não dar erro.

A API do Pontoeiro está na decisão 13.

## Quem faz o pedido

Não há autenticação real nesta fase. O cliente diz quem é no cabeçalho `X-User`, com o **id do utilizador**. Os casos de uso que precisam de saber quem faz o pedido exigem o cabeçalho:

- **H** (registar restauro): o funcionário que regista;
- **L**, **M**, **N** e **O**: o sócio que reserva, cancela, levanta ou devolve;
- **pontos de um sócio** (fase 3): quem consulta, que fica registado como autor no Pontoeiro.

Nesta fase não se verifica se quem adiciona títulos ou exemplares, ou muda o estado de um exemplar, é um funcionário, porque a autenticação é *mock* e qualquer cliente pode escrever o id que quiser no cabeçalho. Quando houver autenticação real, essa verificação entra no mesmo ponto onde se lê o `X-User`.

## Códigos de estado

| Código | Quando |
|---|---|
| `200` | Leitura ou alteração bem feita |
| `201` | Criação bem feita (com o cabeçalho `Location` do recurso criado) |
| `400` | Pedido mal formado: faltam dados, os dados são inválidos ou falta o `X-User` |
| `404` | O recurso não existe (clube, título, exemplar, utilizador, reserva ou aluguer), incluindo o utilizador do `X-User` |
| `409` | O pedido viola uma regra de negócio (por exemplo, não há exemplares disponíveis ou o sócio já está no limite), outro pedido alterou o mesmo exemplar ao mesmo tempo, ou os dados violam uma restrição da base de dados |

Nunca se responde `500` por uma regra de negócio violada.

## Porquê assim

- **Recursos no plural e ações como subrecursos.** Os caminhos são substantivos (`/clubes`, `/reservas`). As ações que mudam o estado de um recurso sem o apagar são subrecursos criados com `POST` (`/cancelamento`, `/devolucao`), porque cancelar uma reserva não a apaga (decisão 6).
- **Um endpoint por tipo de título e de utilizador.** Cada tipo tem campos obrigatórios diferentes. Com um endpoint por tipo, cada pedido tem o seu DTO, validado com as suas anotações.
- **Levantar é criar um aluguer.** Um levantamento começa um aluguer, por isso é um `POST /api/alugueres`. O pedido traz a reserva (levantar com reserva) ou o código de barras do exemplar (levantar sem reserva).
- **O sócio vem do cabeçalho e não do corpo.** Quem reserva ou levanta é quem faz o pedido. Quando houver autenticação real, só muda o sítio de onde vem o utilizador, e os endpoints ficam iguais.
