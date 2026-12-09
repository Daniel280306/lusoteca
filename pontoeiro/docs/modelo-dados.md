# Modelo de dados

```mermaid
erDiagram
    MEMBRO ||--o{ LOTE : "recebe"
    MEMBRO ||--o{ RESGATE : "faz"
    MEMBRO ||--o{ CONSULTA : "é consultado em"
    RESGATE ||--|{ CONSUMO : "tem"
    LOTE ||--o{ CONSUMO : "é consumido em"

    MEMBRO {
        int id PK
        varchar email UK
        varchar nome
    }
    LOTE {
        int id PK
        int membro_id FK
        int pontos
        date data_atribuicao
        date data_validade
        varchar motivo
        varchar referencia_externa
    }
    RESGATE {
        int id PK
        int membro_id FK
        int pontos
        date data_resgate
        varchar motivo
        varchar referencia_externa
    }
    CONSUMO {
        int resgate_id PK,FK
        int lote_id PK,FK
        int pontos
    }
    CONSULTA {
        int id PK
        varchar autor
        int membro_id FK
        timestamp instante
    }
    ESCALAO {
        int id PK
        varchar nome UK
        int pontos_minimos UK
    }
```

## Tabelas

- **membro** - quem participa no programa. O email é único.
- **lote** - uma atribuição de pontos. Cada atribuição cria um lote com a sua validade.
- **resgate** - um pedido para gastar pontos.
- **consumo** - quantos pontos um resgate tirou de cada lote. Um resgate pode tirar de vários lotes e um lote pode ser usado por vários resgates.
- **consulta** - registo de auditoria de cada consulta de saldo.
- **escalao** - os limiares dos escalões. Não se liga a nenhuma tabela, é só configuração.

As razões das escolhas estão em [decisoes.md](decisoes.md).
