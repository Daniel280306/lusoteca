-- Dados de teste da LusoTeca. Carregados pelo Spring depois de o Hibernate criar as tabelas.
-- Os ids são gerados pela base de dados; as ligações são feitas por subconsultas (pelo nome,
-- email ou código de barras), para os ids novos criados pela API não colidirem com estes.
--
-- O que há para experimentar:
--   * alugueres devolvidos fora do prazo (Ana, Carla, Diogo) e dentro do prazo (Bruno, Carla);
--   * um aluguer ainda ativo (Ana, LUSO-0002);
--   * os alugueres ativos do Bruno para o vídeo (D3, D4, D5), no fim do ficheiro;
--   * um exemplar em restauro (LUSO-0004) e outro com um restauro já terminado (LUSO-0008);
--   * um exemplar reservado (LUSO-0005) e um perdido (LUSO-0010);
--   * títulos que nunca foram alugados: Livro do Desassossego, Capitães de Abril e Azul.

-- Subscrições (decisão 3)
INSERT INTO subscricao (nome, max_alugueres, prazo_dias) VALUES ('BASE', 2, 14);
INSERT INTO subscricao (nome, max_alugueres, prazo_dias) VALUES ('PLUS', 5, 21);

-- Pontos de cada evento (decisão 17): mudar os valores ou acrescentar eventos é só mudar dados
INSERT INTO regra_pontos (evento, pontos, meses_validade) VALUES ('DEVOLUCAO_NO_PRAZO', 10, 12);

-- Clubes
INSERT INTO clube (nome, morada, latitude, longitude, horario)
VALUES ('LusoTeca Lisboa', 'Rua da Prata 120, Lisboa', 38.7101, -9.1366, '10h-20h');
INSERT INTO clube (nome, morada, latitude, longitude, horario)
VALUES ('LusoTeca Porto', 'Rua de Santa Catarina 300, Porto', 41.1496, -8.6067, '10h-19h');

-- Títulos (SINGLE_TABLE: a coluna dtype diz o tipo)
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, isbn, autor)
VALUES ('Livro', 'Os Maias', 'Porto Editora', 1888, '978-972-0-04900-1', 'Eça de Queirós');
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, isbn, autor)
VALUES ('Livro', 'Memorial do Convento', 'Porto Editora', 1982, '978-972-0-04901-8', 'José Saramago');
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, isbn, autor)
VALUES ('Livro', 'Livro do Desassossego', 'Assírio & Alvim', 1982, '978-972-37-0001-5', 'Fernando Pessoa');
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, duracao, classificacao_etaria)
VALUES ('Filme', 'Aniki-Bóbó', 'Tobis Portuguesa', 1942, 71, 6);
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, duracao, classificacao_etaria)
VALUES ('Filme', 'Capitães de Abril', 'JBA Produções', 2000, 123, 12);
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, min_jogadores, max_jogadores, duracao_media)
VALUES ('JogoTabuleiro', 'Catan', 'Kosmos', 1995, 3, 4, 90);
INSERT INTO titulo (dtype, nome, editora, ano_publicacao, min_jogadores, max_jogadores, duracao_media)
VALUES ('JogoTabuleiro', 'Azul', 'Plan B Games', 2017, 2, 4, 45);

-- Exemplares (version = 0 por causa do @Version)
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0001', 'ALUGADO', 0, (SELECT id FROM titulo WHERE nome = 'Os Maias'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0002', 'ALUGADO', 0, (SELECT id FROM titulo WHERE nome = 'Os Maias'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0003', 'ALUGADO', 0, (SELECT id FROM titulo WHERE nome = 'Memorial do Convento'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0004', 'EM_RESTAURO', 0, (SELECT id FROM titulo WHERE nome = 'Aniki-Bóbó'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0005', 'RESERVADO', 0, (SELECT id FROM titulo WHERE nome = 'Catan'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0006', 'DISPONIVEL', 0, (SELECT id FROM titulo WHERE nome = 'Livro do Desassossego'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0007', 'DISPONIVEL', 0, (SELECT id FROM titulo WHERE nome = 'Azul'), (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0008', 'DISPONIVEL', 0, (SELECT id FROM titulo WHERE nome = 'Memorial do Convento'), (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0009', 'DISPONIVEL', 0, (SELECT id FROM titulo WHERE nome = 'Aniki-Bóbó'), (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0010', 'PERDIDO', 0, (SELECT id FROM titulo WHERE nome = 'Catan'), (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0011', 'DISPONIVEL', 0, (SELECT id FROM titulo WHERE nome = 'Capitães de Abril'), (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));
INSERT INTO exemplar (codigo_barras, estado, version, titulo_id, clube_id)
VALUES ('LUSO-0012', 'ALUGADO', 0, (SELECT id FROM titulo WHERE nome = 'Os Maias'), (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));

-- Utilizadores (SINGLE_TABLE: sócios com subscrição, funcionários com clube)
INSERT INTO utilizador (dtype, nome, email, subscricao_id)
VALUES ('Socio', 'Ana Silva', 'ana.silva@exemplo.pt', (SELECT id FROM subscricao WHERE nome = 'BASE'));
INSERT INTO utilizador (dtype, nome, email, subscricao_id)
VALUES ('Socio', 'Bruno Costa', 'bruno.costa@exemplo.pt', (SELECT id FROM subscricao WHERE nome = 'PLUS'));
INSERT INTO utilizador (dtype, nome, email, subscricao_id)
VALUES ('Socio', 'Carla Mendes', 'carla.mendes@exemplo.pt', (SELECT id FROM subscricao WHERE nome = 'BASE'));
INSERT INTO utilizador (dtype, nome, email, subscricao_id)
VALUES ('Socio', 'Diogo Ferreira', 'diogo.ferreira@exemplo.pt', (SELECT id FROM subscricao WHERE nome = 'PLUS'));
INSERT INTO utilizador (dtype, nome, email, clube_id)
VALUES ('Funcionario', 'Eva Rocha', 'eva.rocha@lusoteca.pt', (SELECT id FROM clube WHERE nome = 'LusoTeca Lisboa'));
INSERT INTO utilizador (dtype, nome, email, clube_id)
VALUES ('Funcionario', 'Filipe Nunes', 'filipe.nunes@lusoteca.pt', (SELECT id FROM clube WHERE nome = 'LusoTeca Porto'));

-- Alugueres: a data prevista é a do levantamento mais o prazo da subscrição (BASE 14, PLUS 21)
-- Devolvidos fora do prazo
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'ana.silva@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0001'), DATE '2026-09-01', DATE '2026-09-15', DATE '2026-09-20');
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'carla.mendes@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0009'), DATE '2026-10-01', DATE '2026-10-15', DATE '2026-10-30');
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'diogo.ferreira@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0012'), DATE '2026-10-20', DATE '2026-11-10', DATE '2026-11-18');
-- Devolvidos dentro do prazo
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0008'), DATE '2026-08-01', DATE '2026-08-22', DATE '2026-08-20');
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0003'), DATE '2026-09-10', DATE '2026-10-01', DATE '2026-09-28');
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'carla.mendes@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0005'), DATE '2026-10-05', DATE '2026-10-19', DATE '2026-10-12');
-- Ativo (ainda não devolvido): o exemplar LUSO-0002 está ALUGADO
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'ana.silva@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0002'), DATE '2026-11-15', DATE '2026-11-29', NULL);

-- Dados do vídeo: alugueres ativos do Bruno (PLUS, prazo de 21 dias). As datas são relativas ao
-- dia em que a aplicação arranca, para os dois primeiros estarem sempre dentro do prazo.
-- D3: devolver dentro do prazo (LUSO-0001), com o Pontoeiro ligado
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0001'), CURRENT_DATE - 3, CURRENT_DATE + 18, NULL);
-- D5: devolver dentro do prazo (LUSO-0003), com o Pontoeiro desligado
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0003'), CURRENT_DATE - 2, CURRENT_DATE + 19, NULL);
-- D4: devolver fora do prazo (LUSO-0012), não dá pontos
INSERT INTO aluguer (socio_id, exemplar_id, data_levantamento, data_prevista_devolucao, data_devolucao)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0012'), CURRENT_DATE - 30, CURRENT_DATE - 9, NULL);
-- D2: o Bruno levanta com a reserva ativa abaixo (LUSO-0005) ou pelo código de barras de um
-- exemplar disponível (LUSO-0006, LUSO-0007, LUSO-0008, LUSO-0009 ou LUSO-0011)

-- Reservas (decisão 6): uma ativa, que retém o LUSO-0005; uma cancelada; uma concluída
INSERT INTO reserva (socio_id, exemplar_id, estado)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0005'), 'ATIVA');
INSERT INTO reserva (socio_id, exemplar_id, estado)
VALUES ((SELECT id FROM utilizador WHERE email = 'diogo.ferreira@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0007'), 'CANCELADA');
INSERT INTO reserva (socio_id, exemplar_id, estado)
VALUES ((SELECT id FROM utilizador WHERE email = 'bruno.costa@exemplo.pt'), (SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0003'), 'CONCLUIDA');

-- Restauros: um em curso (sem data de fim) e um já terminado
INSERT INTO restauro (exemplar_id, funcionario_id, data_inicio, data_fim, descricao, custo)
VALUES ((SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0004'), (SELECT id FROM utilizador WHERE email = 'eva.rocha@lusoteca.pt'), DATE '2026-11-10', NULL, 'Caixa do DVD partida', 8.50);
INSERT INTO restauro (exemplar_id, funcionario_id, data_inicio, data_fim, descricao, custo)
VALUES ((SELECT id FROM exemplar WHERE codigo_barras = 'LUSO-0008'), (SELECT id FROM utilizador WHERE email = 'filipe.nunes@lusoteca.pt'), DATE '2026-09-01', DATE '2026-09-10', 'Lombada descolada', 15.00);
