-- Tabelas, chaves e restrições do Pontoeiro

CREATE TABLE membro (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE lote (
    id SERIAL PRIMARY KEY,
    membro_id INT NOT NULL,
    pontos INT NOT NULL CHECK (pontos > 0),
    data_atribuicao DATE NOT NULL,
    data_validade DATE NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    referencia_externa VARCHAR(255) NOT NULL,
    FOREIGN KEY (membro_id) REFERENCES membro(id),
    -- idempotência: a mesma referência nunca dá dois lotes ao mesmo membro
    UNIQUE (membro_id, referencia_externa)
);

CREATE TABLE resgate (
    id SERIAL PRIMARY KEY,
    membro_id INT NOT NULL,
    pontos INT NOT NULL CHECK (pontos > 0),
    data_resgate DATE NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    referencia_externa VARCHAR(255) NOT NULL,
    FOREIGN KEY (membro_id) REFERENCES membro(id)
);

CREATE TABLE consumo (
    resgate_id INT NOT NULL,
    lote_id INT NOT NULL,
    pontos INT NOT NULL CHECK (pontos > 0),
    PRIMARY KEY (resgate_id, lote_id),
    FOREIGN KEY (resgate_id) REFERENCES resgate(id),
    FOREIGN KEY (lote_id) REFERENCES lote(id)
);

CREATE TABLE consulta (
    id SERIAL PRIMARY KEY,
    autor VARCHAR(255) NOT NULL,
    membro_id INT NOT NULL,
    instante TIMESTAMP NOT NULL,
    FOREIGN KEY (membro_id) REFERENCES membro(id)
);

CREATE TABLE escalao (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(20) NOT NULL UNIQUE,
    pontos_minimos INT NOT NULL UNIQUE CHECK (pontos_minimos >= 0)
);

INSERT INTO escalao (nome, pontos_minimos) VALUES ('BRONZE', 0), ('PRATA', 500), ('OURO', 2000);
