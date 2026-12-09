# Decisões de desenho

## 1. Resgates com tabela de consumo

Os lotes nunca são alterados. Quando há um resgate, guardamos o resgate e, na tabela `consumo`, quanto foi tirado de cada lote.

Pensámos em ter uma coluna "pontos restantes" no lote, mas assim perdia-se o histórico: não dava para saber o saldo numa data passada (T9). Com o consumo, o saldo numa data é sempre calculado:

> pontos dos lotes válidos nessa data - pontos consumidos desses lotes por resgates feitos até essa data

Isto também segue a indicação do enunciado de que o saldo é derivado dos lotes e nunca guardado como um valor.

## 2. O resgate guarda motivo e referência externa

O enunciado diz que cada movimento regista um motivo e uma referência externa, e um resgate também é um movimento. Por isso o resgate tem estes dois campos, tal como a atribuição.

## 3. Escalões numa tabela

O enunciado fala em limiares configuráveis. Com uma tabela `escalao`, mudar os limiares é mudar dados, sem tocar no código. Os três escalões (BRONZE 0, PRATA 500, OURO 2000) são inseridos no próprio `schema.sql`, para existirem também nos testes, que só carregam esse ficheiro.

## 4. Nomes em português

Tabelas, classes e métodos usam os termos do enunciado (membro, lote, resgate...). Assim o código e o enunciado falam a mesma língua.

## 5. Validade de um lote

Um lote está disponível até ao dia da validade, inclusive. O enunciado diz que os pontos deixam de estar disponíveis "passada essa data", ou seja, a partir do dia seguinte.

## 6. A ligação é passada aos gateways

O projeto-base dá uma ligação nova sempre que se chama o `ConnectionManager`. Se cada gateway abrisse a sua, não dava para desfazer um resgate a meio, e o enunciado diz que nesse caso nada pode ficar alterado.

Por isso o script abre uma ligação no início de cada caso de uso e passa-a a todos os gateways que usa. Assim tudo fica na mesma transação: se correr bem faz-se commit, se falhar faz-se rollback. Todos os métodos dos gateways recebem a ligação, mesmo as leituras, para ficarem todos iguais.

## 7. O que os casos de uso devolvem

Os scripts nunca devolvem gateways a quem os chama, porque os gateways são da camada de dados e têm coisas internas como o `membro_id`. Quando um caso de uso tem de devolver vários dados juntos (o histórico de consultas, ou o saldo com o escalão e os pontos a expirar), criamos um `record` no package `business` só com esses dados. O membro aparece sempre pelo email, que é como o enunciado o identifica.

## 8. Casos de uso de pontos numa só classe

A atribuição, o resgate e a consulta de saldo tratam todos de pontos, e o resgate e a consulta precisam da mesma conta: quantos pontos o membro tem disponíveis numa data. Para essa conta não ficar repetida, estes três casos de uso ficam juntos em `PontosTransactionScripts` e a conta é um método privado dessa classe. Não existe uma tabela "pontos", mas o nome diz bem o que a classe trata.

## 9. Datas com `java.time`

As regras do Pontoeiro são quase todas contas com datas: se um lote ainda é válido num dia, o que expira nos 30 dias seguintes, os pontos dos últimos 12 meses. Com `LocalDate` estas contas escrevem-se diretamente (`isBefore`, `isAfter`, `plusDays`, `minusMonths`). Com o `java.sql.Date` que se usou nas aulas seriam muito mais trabalhosas.

Por isso, dentro do programa as datas são `LocalDate` e o instante de uma consulta é `LocalDateTime`. A conversão para os tipos da base de dados é feita só no gateway, no `insert` e no `load`, por isso o resto do código nunca vê os tipos do JDBC.

## 10. Pontos a expirar nos trinta dias seguintes

Contam os lotes cuja validade fica entre a data da consulta e trinta dias depois, com os dois extremos incluídos. Um lote que expira no próprio dia conta, porque ainda pode ser usado nesse dia mas perde-se a seguir. Um lote que expira exatamente trinta dias depois também conta. De cada lote conta só o que ainda está disponível, por isso pontos já gastos não aparecem como pontos a expirar.

## 11. Outras regras dos casos de uso

- **Validações.** Registar um membro exige email e nome preenchidos. Atribuir exige pontos maiores que zero, uma validade que não seja anterior a hoje (hoje é aceite) e um membro que exista. Resgatar exige pontos maiores que zero, um membro que exista e saldo suficiente. Consultar o saldo exige uma data, um autor preenchido (o enunciado obriga a registar o autor de cada consulta) e um membro que exista; a data pode ser passada ou futura. O motivo e a referência externa não são validados, porque o serviço não lhes dá significado.
- **Datas automáticas.** A data de atribuição de um lote e a data de um resgate são sempre o dia em que a operação é feita. O enunciado não as pede como dados de entrada.
- **Empates na validade.** Se dois lotes têm a mesma validade, o resgate consome primeiro o que foi criado antes.
- **Ordem do histórico.** O histórico de auditoria vem da consulta mais antiga para a mais recente.
- **O que fica na auditoria.** Só ficam registadas as consultas de saldo que correm bem. Uma consulta rejeitada (sem data, sem autor ou com um email que não existe) não chega a mostrar dados de nenhum membro, por isso não há nada a auditar; e, com um email que não existe, nem haveria um membro para associar ao registo. O instante guardado é o momento em que a consulta é feita, e não a data consultada: uma consulta feita hoje ao saldo de há um mês fica registada com o instante de hoje.

## 12. Escalão nos últimos doze meses

O escalão conta os pontos atribuídos desde doze meses antes da data da consulta até essa data, com os dois extremos incluídos. O enunciado diz que só deixam de contar os pontos atribuídos há mais de doze meses, por isso um lote atribuído há exatamente doze meses ainda conta. Contam os pontos originais de cada lote, mesmo os que já foram gastos ou já expiraram.

## 13. Como os testes verificam de que lote saiu um resgate

Nos testes T11 e T12 não chega ver o saldo de hoje. Se um membro tem dois lotes de 300 pontos e resgata 100, o saldo de hoje é 500 quer os pontos saiam do lote certo quer do errado. O que o teste tem de provar é de que lote saíram.

Para o provar, usamos a consulta de saldo (caso D) numa data futura, depois de o lote com a validade mais próxima ter expirado. Nessa data só conta o outro lote, e o saldo mostra quanto lhe foi tirado. É mais simples do que ir buscar os lotes e os consumos com os gateways, e verifica o resultado que o enunciado pede: o saldo.

Exemplo do T12: o lote A tem 100 pontos e validade daqui a 10 dias, o lote B tem 200 pontos e validade daqui a 100 dias, e resgatam-se 150. Hoje o saldo é 150. Daqui a 11 dias o lote A já expirou:

- se o resgate esgotou primeiro o A e tirou só 50 ao B, o saldo continua a ser 150;
- se tivesse começado pelo B, o B teria ficado com 50 e o saldo seria 50.

A consulta numa data futura é possível porque o caso D recebe a data e o saldo é sempre calculado a partir dos lotes e dos consumos (decisão 1), em vez de ser um valor guardado.
