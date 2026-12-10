-- Dados de teste do Pontoeiro. Só são usados no Docker (os testes não carregam este ficheiro).
-- As datas são relativas a hoje (CURRENT_DATE), para os pontos "prestes a expirar" continuarem
-- prestes a expirar em qualquer dia em que o projeto seja corrido.

INSERT INTO membro (email, nome) VALUES
    ('ana@exemplo.pt', 'Ana'),       -- id 1: vários lotes válidos (ordem de criação ≠ ordem de validade)
    ('bruno@exemplo.pt', 'Bruno'),   -- id 2: pontos prestes a expirar e pontos já expirados
    ('carla@exemplo.pt', 'Carla');   -- id 3: só pontos já expirados

INSERT INTO lote (membro_id, pontos, data_atribuicao, data_validade, motivo, referencia_externa) VALUES
    -- Ana: o lote criado primeiro é o que expira por último
    (1, 300, CURRENT_DATE - 60, CURRENT_DATE + 300, 'compra', 'enc-1001'),
    (1, 200, CURRENT_DATE - 30, CURRENT_DATE + 90, 'compra', 'enc-1002'),
    (1, 100, CURRENT_DATE - 10, CURRENT_DATE + 20, 'promocao', 'promo-01'),
    -- Bruno: um lote já expirado, um prestes a expirar e um com prazo longo
    (2, 250, CURRENT_DATE - 200, CURRENT_DATE - 15, 'compra', 'enc-2001'),
    (2, 150, CURRENT_DATE - 80, CURRENT_DATE + 5, 'compra', 'enc-2002'),
    (2, 400, CURRENT_DATE - 20, CURRENT_DATE + 200, 'aniversario', 'aniv-2026'),
    -- Carla: todos os lotes já expiraram
    (3, 120, CURRENT_DATE - 300, CURRENT_DATE - 30, 'compra', 'enc-3001'),
    (3, 80, CURRENT_DATE - 100, CURRENT_DATE - 1, 'promocao', 'promo-02');

-- Sócios da LusoTeca (fase 3): o mesmo email nos dois sistemas. Começam sem pontos, para a
-- demonstração mostrar os pontos ganhos nas devoluções dentro do prazo. Um sócio novo no data.sql
-- da LusoTeca tem de ser acrescentado também aqui.
INSERT INTO membro (email, nome) VALUES
    ('ana.silva@exemplo.pt', 'Ana Silva'),
    ('bruno.costa@exemplo.pt', 'Bruno Costa'),
    ('carla.mendes@exemplo.pt', 'Carla Mendes'),
    ('diogo.ferreira@exemplo.pt', 'Diogo Ferreira');
