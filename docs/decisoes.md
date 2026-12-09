# Decisões de desenho

## 1. Títulos e exemplares são entidades diferentes

O que se aluga não é um título, é um exemplar: uma cópia física desse título, num clube. Por isso o `Titulo` tem os dados da obra (nome, editora, ano) e o `Exemplar` tem o código de barras, o clube onde está e o estado.

A reserva é feita sobre um título num clube, mas fica logo com um exemplar retido. Quando o sócio levanta, o aluguer é desse exemplar. É assim que uma reserva sobre um título se converte no aluguer de um exemplar concreto.

## 2. Herança com uma tabela por hierarquia (`SINGLE_TABLE`)

Há duas hierarquias: os títulos (jogo de tabuleiro, filme, livro) e os utilizadores (sócio, funcionário). Nas duas usamos `SINGLE_TABLE`: todos os títulos ficam na tabela `titulo` e todos os utilizadores na tabela `utilizador`, com uma coluna que diz o tipo de cada linha.

- **Porquê:** listar o catálogo, com ou sem filtro por tipo, é uma consulta a uma só tabela, sem joins. As subclasses têm poucos atributos próprios, por isso a tabela não fica com muitas colunas.
- **O custo:** as colunas que só existem numa subclasse (por exemplo, o ISBN do livro, a subscrição do sócio ou o clube do funcionário) ficam vazias nas outras linhas, por isso não podem ser `NOT NULL` na base de dados. Essas garantias ficam nas entidades.

Pensámos em `JOINED` (uma tabela por classe, ligadas pelo id), que permitiria essas restrições, mas cada consulta ao catálogo passaria a precisar de joins com as três tabelas das subclasses.

## 3. Subscrições numa tabela

O enunciado pede que se possam acrescentar tipos de subscrição, ou alterar os seus valores, sem mudar a lógica de negócio. Por isso a `Subscricao` é uma entidade com o nome, o máximo de alugueres em simultâneo e o prazo de devolução, e cada sócio aponta para a sua.

Acrescentar um tipo novo é inserir uma linha, e mudar os valores é mudar dados, sem tocar no código. É a mesma ideia dos escalões na fase 1. O prazo de 14 dias "por defeito" é o da subscrição BASE.

Pensámos num `enum` com os valores lá dentro, mas aí um tipo novo obrigava a mudar o código.

## 4. Estado do exemplar

Os estados de um exemplar são os do enunciado (`DISPONIVEL`, `RESERVADO`, `ALUGADO`, `EM_RESTAURO`, `PERDIDO`) e ficam num `enum` guardado como texto. Ao contrário das subscrições, não se pede para acrescentar estados, e as regras dependem de cada um.

As mudanças de estado são feitas por métodos do próprio `Exemplar`, que recusam as que não são permitidas (por exemplo, levantar um exemplar `EM_RESTAURO`). Assim a regra está num só sítio, e não repetida em cada caso de uso.

## 5. A reserva guarda o sócio e o exemplar retido

Uma reserva só é aceite se houver um exemplar disponível desse título nesse clube, por isso tem sempre um exemplar retido. Esse exemplar já sabe o seu título e o seu clube, por isso a reserva não os guarda outra vez. Se os guardasse, a mesma informação ficaria em dois sítios e podia deixar de bater certo.

## 6. Estado da reserva

A reserva tem um estado: `ATIVA` enquanto o exemplar está retido, `CANCELADA` se o sócio desistir e `CONCLUIDA` quando o sócio levanta o exemplar. Cancelar não apaga a reserva, para não se perder o histórico.

## 7. Concorrência

O `Exemplar` tem um campo `@Version`. Quando dois sócios tentam reservar ou levantar o mesmo exemplar ao mesmo tempo, os dois leem a mesma versão, mas só o primeiro consegue gravar. O segundo falha porque a versão já mudou, e a operação é rejeitada com `409`. Assim o mesmo exemplar nunca fica com duas reservas ou dois alugueres ativos.

O `@Version` não chega para o limite de alugueres: se um sócio levantar dois exemplares diferentes ao mesmo tempo, cada pedido altera um exemplar diferente e os dois contariam os mesmos alugueres ativos. Por isso, ao levantar, o sócio é lido com bloqueio pessimista (`@Lock`): o segundo pedido espera que o primeiro acabe e só depois conta. Usamo-lo só aqui, e só atrasa levantamentos do mesmo sócio.

O email e o código de barras são únicos também na base de dados, porque dois pedidos simultâneos podem passar ambos a verificação do handler. O que a base de dados recusar responde `409`.

## 8. Relações como associações

As relações são associações entre entidades (`@ManyToOne`), e não campos com o id da outra tabela. A única relação nos dois sentidos é a do clube com os seus exemplares (`@OneToMany(mappedBy)`), porque os detalhes de um clube mostram os exemplares que lhe pertencem. As outras só precisam de ser navegadas num sentido.

## 9. Integração com o Pontoeiro

*Fase 2.* A integração foi implementada na fase 3, com as decisões 12 a 19. Destas ideias, mudou só o momento da chamada: deixou de ser dentro do caso de uso da devolução (decisão 15).

A integração não é implementada nesta fase, mas o desenho já a prevê. A LusoTeca nunca calcula pontos: só avisa o Pontoeiro do que aconteceu, e é o Pontoeiro que gere os pontos e os escalões.

- **Quem é o membro.** No Pontoeiro um membro é identificado pelo email. O `Utilizador` da LusoTeca já tem email, por isso é esse o elo entre os dois sistemas, sem ser preciso guardar mais nada.
- **Quando se avisa.** O momento é a devolução (caso de uso O). O `Aluguer` já guarda a data prevista e a data efetiva de devolução, por isso sabe se foi dentro do prazo. Nessa altura, o service da devolução poderá chamar o Pontoeiro, dentro do mesmo caso de uso.
- **O que se envia.** O motivo e a referência externa de cada movimento são texto sem significado para o Pontoeiro. A referência externa pode ser o id do aluguer, para se saber de onde veio cada atribuição.
- **O escalão.** Os detalhes de um sócio (caso de uso K) poderão mostrar o escalão, pedido ao Pontoeiro pelo email do sócio. A LusoTeca não o guarda.

## 10. Regras das reservas e alugueres

- **Só sócios reservam.** Uma reserva pertence a um sócio, por isso um funcionário que tente reservar é recusado com `409`.
- **Que exemplar fica retido.** O enunciado só diz que se retém um exemplar disponível do título nesse clube. Fica retido o de id mais baixo, para o resultado ser sempre o mesmo e os testes serem previsíveis.
- **Várias reservas do mesmo título.** Um sócio pode reservar o mesmo título mais do que uma vez, desde que haja exemplares disponíveis. O enunciado não o proíbe, e as reservas não contam para o limite de alugueres.
- **Quem cancela.** Só o sócio que fez a reserva a pode cancelar, e só enquanto está ativa. Nos outros casos o pedido é recusado com `409`.
- **Dois pedidos ao mesmo tempo.** Se dois sócios reservarem ao mesmo tempo e houver mais do que um exemplar disponível, os dois podem tentar reter o mesmo, e o segundo é recusado mesmo havendo outro livre. Preferimos recusar, e o sócio tenta de novo, a correr o risco de dar o mesmo exemplar a duas reservas (decisão 7).
- **Levantar um exemplar reservado.** Um exemplar reservado só se levanta pela reserva, e só pelo sócio que a fez. Pelo código de barras só se levantam exemplares disponíveis, mesmo que quem pede seja o dono da reserva.
- **Data do levantamento.** A data de levantamento é sempre o dia em que o pedido é feito; o cliente não a escolhe. A data prevista de devolução é essa data mais o prazo da subscrição do sócio. Para testar devoluções fora do prazo, os testes criam alugueres com datas passadas diretamente na base de dados.
- **Limite de alugueres.** Contam os alugueres ainda não devolvidos; as reservas não contam. O limite é verificado antes de tudo, por isso um sócio no limite é recusado mesmo que traga uma reserva.
- **Quem devolve.** Só o sócio que fez o aluguer o pode devolver, e só enquanto está ativo. A data de devolução é o dia em que o pedido é feito.
- **Dentro ou fora do prazo.** Uma devolução está fora do prazo se for feita depois da data prevista; no próprio dia previsto ainda está dentro. Não se guarda: é calculado a partir das duas datas que o aluguer já tem.

## 11. Regras dos restauros e das mudanças de estado

- **Que exemplares entram em restauro.** Só um exemplar `DISPONIVEL`. Um exemplar reservado ou alugado está com um sócio, e um perdido não está no clube.
- **Mudar o estado à mão (caso de uso G).** Um funcionário só pode dar um exemplar como saído do restauro ou encontrado (passa a `DISPONIVEL`), ou dar como perdido um exemplar disponível. `RESERVADO`, `ALUGADO` e `EM_RESTAURO` só se atingem pelos seus casos de uso.

# Fase 3

## 12. Um repositório, quatro contentores

O Pontoeiro foi copiado para a pasta `pontoeiro/`, como pede o enunciado, e continua a ser um projeto Maven separado, com Transaction Script e Row Data Gateway. Só ganhou a camada de apresentação (controllers REST), que chama os transaction scripts que já existiam.

A interface web dos sócios (Thymeleaf) fica dentro da própria aplicação LusoTeca. Tal como no exemplo das aulas, o controller web chama os mesmos services que a API REST. Assim os casos de uso não se repetem e não é preciso um terceiro servidor. A aplicação JavaFX dos funcionários é outro projeto Maven, na pasta `javafx/`, que corre na máquina do utilizador e usa a API REST da LusoTeca.

O `docker-compose.yml` da raiz arranca quatro contentores: a base de dados e a aplicação da LusoTeca, e a base de dados e a aplicação do Pontoeiro. Cada sistema tem a sua base de dados, e a LusoTeca só fala com o Pontoeiro pela API REST.

## 13. API REST do Pontoeiro

| Método e caminho | Corpo do pedido | Resposta |
|---|---|---|
| `POST /api/membros` | email, nome | `201` com o membro; `409` se o email já existe |
| `POST /api/membros/{email}/atribuicoes` | pontos, data de validade, motivo, referência externa | `201` se criou o lote; `200` se a referência já tinha sido usada (decisão 14); `404` se o membro não existe |
| `GET /api/membros/{email}/saldo?data=AAAA-MM-DD&autor=...` | — | `200` com o saldo, o escalão e os pontos a expirar |

- **O membro é identificado pelo email**, que é como o enunciado o identifica e é o elo com a LusoTeca. O id interno do Pontoeiro nunca sai do serviço.
- **A atribuição é um subrecurso do membro**: os pontos pertencem sempre a um membro.
- **A data e o autor do saldo são parâmetros do pedido** porque uma consulta não altera dados (é um `GET`). O autor fica registado na auditoria, como na fase 1.
- Os erros seguem a regra da LusoTeca: `400` para dados inválidos, `404` para um membro que não existe, `409` para uma regra violada.

## 14. Idempotência da atribuição de pontos

A atribuição de pontos é idempotente pela **referência externa**. A LusoTeca usa como referência o id do aluguer (`aluguer-<id>`), que é único.

O Pontoeiro, antes de criar um lote, verifica se esse membro já tem um lote com a mesma referência. Se tiver, não cria outro e responde `200`, como se tivesse acabado de o criar. Repetir o mesmo pedido uma, duas ou dez vezes deixa sempre um só lote. Como rede de segurança, a tabela `lote` tem uma restrição `UNIQUE (membro_id, referencia_externa)`, que apanha dois pedidos iguais ao mesmo tempo.

A idempotência fica do lado de quem recebe, porque quem envia nunca sabe ao certo se um pedido chegou. Se o Pontoeiro gravar o lote mas a resposta se perder (por exemplo, a ligação cai), a LusoTeca vai tentar outra vez, e o Pontoeiro reconhece a referência.

O registo de um membro também se pode repetir: se o email já existe, a LusoTeca trata o `409` como "já está registado" e segue em frente.

## 15. Tolerância a falhas: pedidos pendentes

A devolução não pode falhar por o Pontoeiro estar desligado. Por isso a devolução não chama o Pontoeiro diretamente: guarda um **pedido pendente**.

1. Na mesma transação da devolução, se foi dentro do prazo, a LusoTeca grava um `PedidoPontoeiro` com tudo o que é preciso para o pedido: o email do sócio, os pontos, a validade, o motivo e a referência. Ou fica gravada a devolução e o pedido, ou nada.
2. Depois de a transação acabar, a LusoTeca tenta logo enviar os pedidos pendentes. Se o Pontoeiro responder, o pedido fica marcado como enviado e o sócio vê o saldo atualizado.
3. Se o Pontoeiro não responder, o pedido fica pendente e a devolução termina bem na mesma. Uma tarefa periódica (`@Scheduled`) volta a tentar os pendentes de poucos em poucos segundos, até o Pontoeiro voltar.

Os pedidos são enviados pela ordem em que foram criados, por isso o registo de um sócio no Pontoeiro chega sempre antes dos pontos dele. Se um pedido for enviado duas vezes, por exemplo se a tarefa periódica e o envio imediato se cruzarem, a idempotência (decisão 14) garante que os pontos só contam uma vez.

Este é o padrão *outbox*. Escolhemos guardar o pedido na base de dados, e não só em memória, para não se perderem pontos se a própria LusoTeca reiniciar antes de os enviar.

## 16. Registo do sócio no Pontoeiro

O sócio é registado no Pontoeiro quando é registado na LusoTeca, com o mesmo mecanismo da decisão 15: o registo grava um pedido pendente com o email e o nome, e o envio é tentado logo a seguir. Os sócios que já existem nos dados de teste da LusoTeca também estão no `data.sql` do Pontoeiro.

## 17. Quantos pontos dá cada evento

A LusoTeca não calcula pontos. Os pontos e a validade de cada evento estão numa tabela, `regra_pontos`, com o evento, os pontos e os meses de validade:

| Evento | Pontos | Validade |
|---|---|---|
| `DEVOLUCAO_NO_PRAZO` | 10 | 12 meses |

Na devolução, a LusoTeca só vai buscar a linha do evento e copia os valores para o pedido. A validade é a data da devolução mais os meses da regra. Mudar os valores ou acrescentar um evento novo é mudar dados, sem tocar na lógica, tal como as subscrições (decisão 3). Se o evento não estiver na tabela, não se atribuem pontos.

## 18. Saldo e escalão nos ecrãs

O saldo e o escalão nunca são guardados na LusoTeca: são pedidos ao Pontoeiro sempre que se mostram os detalhes de um sócio, na web (caso de uso T) e no JavaFX (caso de uso L). A LusoTeca tem um endpoint, `GET /api/utilizadores/{id}/pontos`, que faz essa consulta, por isso o JavaFX nunca fala com o Pontoeiro diretamente. O autor da consulta é quem a pede (o funcionário, no JavaFX, ou o próprio sócio, na web).

Se o Pontoeiro estiver desligado, a página mostra "saldo indisponível" em vez de dar erro.

## 19. Login mock

Nas duas interfaces, o utilizador entra com o email e qualquer palavra-passe. A LusoTeca confirma que o email é de um funcionário (JavaFX) ou de um sócio (web). Depois disso:

- o JavaFX guarda o id do funcionário e envia-o no cabeçalho `X-User` de cada pedido, como na fase 2;
- a web guarda o id do sócio na sessão HTTP.
