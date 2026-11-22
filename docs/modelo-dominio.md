# Modelo de domínio

```mermaid
classDiagram
    class Clube {
        Long id
        String nome
        String morada
        double latitude
        double longitude
        String horario
    }
    class Titulo {
        <<abstract>>
        Long id
        String nome
        String editora
        int anoPublicacao
    }
    class JogoTabuleiro {
        int minJogadores
        int maxJogadores
        int duracaoMedia
    }
    class Filme {
        int duracao
        int classificacaoEtaria
    }
    class Livro {
        String isbn
        String autor
    }
    class Exemplar {
        Long id
        String codigoBarras
        EstadoExemplar estado
        Long version
    }
    class Utilizador {
        <<abstract>>
        Long id
        String nome
        String email
    }
    class Socio
    class Funcionario
    class Subscricao {
        Long id
        String nome
        int maxAlugueres
        int prazoDias
    }
    class Reserva {
        Long id
        EstadoReserva estado
    }
    class Aluguer {
        Long id
        LocalDate dataLevantamento
        LocalDate dataPrevistaDevolucao
        LocalDate dataDevolucao
    }
    class Restauro {
        Long id
        LocalDate dataInicio
        LocalDate dataFim
        String descricao
        BigDecimal custo
    }
    class EstadoExemplar {
        <<enumeration>>
        DISPONIVEL
        RESERVADO
        ALUGADO
        EM_RESTAURO
        PERDIDO
    }
    class EstadoReserva {
        <<enumeration>>
        ATIVA
        CANCELADA
        CONCLUIDA
    }

    Titulo <|-- JogoTabuleiro
    Titulo <|-- Filme
    Titulo <|-- Livro
    Utilizador <|-- Socio
    Utilizador <|-- Funcionario

    Clube "1" <-- "*" Exemplar : pertence a
    Clube "1" --> "*" Exemplar : exemplares
    Titulo "1" <-- "*" Exemplar : é cópia de
    Clube "1" <-- "*" Funcionario : está afeto a
    Subscricao "1" <-- "*" Socio : tem
    Socio "1" <-- "*" Reserva : feita por
    Exemplar "1" <-- "*" Reserva : exemplar retido
    Socio "1" <-- "*" Aluguer : feito por
    Exemplar "1" <-- "*" Aluguer : exemplar alugado
    Exemplar "1" <-- "*" Restauro : exemplar restaurado
    Funcionario "1" <-- "*" Restauro : registado por
```

## Entidades

- **Clube** - um clube da rede. Conhece os seus exemplares (para mostrar nos detalhes do clube).
- **Titulo** - uma obra do catálogo. É abstrato: cada título é um **JogoTabuleiro**, um **Filme** ou um **Livro**, cada um com os seus atributos.
- **Exemplar** - uma cópia física de um título, num clube, identificada pelo código de barras. Tem um estado e é o que se reserva, aluga e restaura.
- **Utilizador** - abstrato, com nome e e-mail (único). Cada utilizador é um **Socio** ou um **Funcionario**.
- **Socio** - tem uma subscrição, que define quantos alugueres pode ter em simultâneo e o prazo de devolução.
- **Funcionario** - está afeto a um clube e regista os restauros.
- **Subscricao** - um tipo de subscrição (BASE, PLUS...) com os seus valores.
- **Reserva** - um sócio reservou um título num clube. Guarda o exemplar que ficou retido.
- **Aluguer** - um sócio levantou um exemplar. A data de devolução fica vazia até o exemplar ser devolvido.
- **Restauro** - uma operação de restauro sobre um exemplar, registada por um funcionário. A data de fim fica vazia até o exemplar sair do restauro.

As razões das escolhas estão em [decisoes.md](decisoes.md).
