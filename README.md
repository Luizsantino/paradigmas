# Sistema de Gerenciamento de Biblioteca

Atividade Prática de Orientação a Objetos e Programação Funcional.

Sistema de biblioteca que gerencia livros, usuários e empréstimos, calcula multas por atraso e gera relatórios e estatísticas. A Programação Orientada a Objetos organiza as entidades e as responsabilidades; a Programação Funcional filtra, transforma e agrega os dados.

## Integrantes

- [Luiz Antonio da Silva santino]


## Linguagem e requisitos

- Linguagem: **Java**
- JDK 17 ou superior
- Maven 3.6 ou superior (opcional; o projeto também compila com `javac`)
- Os dados ficam em memória, sem banco de dados

## Estrutura do projeto

```
src/main/java
├── Main.java
├── model
│   ├── Biblioteca.java
│   ├── Livro.java
│   ├── Usuario.java
│   ├── Emprestimo.java
│   ├── DetalheMulta.java
│   └── RelatorioMultas.java
└── service
    └── FuncoesPurasService.java
```

| Classe | Responsabilidade |
|---|---|
| `Livro` | Representa um livro do acervo (identificador, título, autor, categoria). Imutável. |
| `Usuario` | Representa uma pessoa cadastrada (identificador, nome, matrícula). Imutável. |
| `Emprestimo` | Representa a retirada de um livro por um usuário, com datas de empréstimo, prevista e efetiva de devolução. |
| `Biblioteca` | Gerencia o estado do sistema: cadastros, empréstimos, devoluções, consultas e estatísticas. Delega os cálculos às funções puras. |
| `FuncoesPurasService` | Reúne as funções puras, sem estado e sem efeitos colaterais. |
| `DetalheMulta` | Resultado imutável da multa de um empréstimo (empréstimo, dias de atraso, valor). |
| `RelatorioMultas` | Resultado imutável do relatório (lista de detalhes e valor total). |

## Funcionalidades

- Cadastrar e consultar livros e usuários
- Consultar livros por categoria (`filter`)
- Registrar empréstimos e devoluções
- Identificar empréstimos ativos em atraso (`filter`)
- Gerar o relatório de multas com data de referência informada (`filter`, `map` e `reduce`)
- Estatísticas: livros por categoria, empréstimos por usuário, empréstimos ativos, empréstimos ativos em atraso e valor total das multas
- Comparação entre uma versão imperativa e uma funcional do cálculo do total de multas

## Regras de negócio

- Um usuário pode ter vários empréstimos; cada empréstimo tem um único usuário e um único livro.
- Um livro não pode estar emprestado a mais de um usuário ao mesmo tempo. Cada livro é um exemplar único.
- Ao devolver, o sistema registra a data de devolução e o livro volta a ficar disponível.
- Um empréstimo está atrasado quando a data prevista de devolução é ultrapassada e o livro ainda não foi devolvido.
- A multa é de R$ 2,00 por dia de atraso. Empréstimos sem atraso não geram multa.
- O relatório de multas considera apenas empréstimos ativos e atrasados, usando uma data de referência.

## Programação funcional

- **Funções puras** (em `FuncoesPurasService`): `calcularMultaPura`, `filtrarLivrosPorCategoriaPura`, `filtrarEmprestimosAtrasadosPura`, `gerarRelatorioMultasPura` e `calcularQuantidadePorCategoriaFuncional`.
- **Relatório de multas:** `filter` seleciona os empréstimos ativos e atrasados, `map` calcula a multa de cada um e `reduce` soma os valores.
- **Estatísticas:** `reduce` é usado na contagem de livros por categoria e de empréstimos por usuário.
- **Imutabilidade:** `Livro`, `Usuario`, `DetalheMulta` e `RelatorioMultas` têm todos os atributos `final`; as consultas devolvem listas não modificáveis e nunca alteram as coleções recebidas.
- **Separação entre regras puras e efeitos colaterais:** cadastros, empréstimos e devoluções (que alteram o estado da `Biblioteca`) ficam separados das funções puras de filtragem, cálculo e agregação.

### Comparação imperativa e funcional

`Biblioteca.calcularMultasImperativo` usa um laço com condicional e um acumulador. `Biblioteca.calcularMultasFuncional` usa `filter`, `map` e `reduce`. Ambas aplicam a mesma função pura `calcularMultaPura` e produzem o mesmo resultado para as mesmas entradas. O `Main` imprime os dois valores e confirma a equivalência.

## Como executar

### Com Maven

Na pasta do projeto:

```
mvn compile exec:java
```

### Com javac

Linux, macOS ou Git Bash:

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

PowerShell:

```
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

### Pela IDE

Abra o projeto como projeto Maven e execute a classe `Main`.

Se os acentos aparecerem incorretos no terminal do Windows, execute `chcp 65001` antes de rodar o programa.

## Demonstração

O `Main` cadastra 3 livros e 2 usuários, registra 3 empréstimos e demonstra, em ordem: consulta por categoria, empréstimos atrasados, recusa de empréstimo de livro já emprestado, relatório de multas, comparação imperativo e funcional, estatísticas, uma devolução e o novo relatório e as novas estatísticas depois dela. Para a data de referência 20/10/2026, o relatório inicial tem multas de R$ 6,00 e R$ 2,00, total de R$ 8,00; depois da devolução do empréstimo E1, o total cai para R$ 2,00.

## Limitações conhecidas

- **Concorrência:** o sistema não é seguro para uso simultâneo. Em `registrarEmprestimo`, a verificação de disponibilidade e a inclusão do empréstimo são passos separados, então duas execuções simultâneas poderiam emprestar o mesmo livro a dois usuários. Funções puras e imutabilidade não resolvem isso, porque o problema está no estado compartilhado e mutável da `Biblioteca`. A solução seria sincronizar o acesso (por exemplo, com `synchronized` ou um lock).
- `Emprestimo` possui um campo mutável (`dataEfetivaDevolucao`), alterado apenas pela operação de gerenciamento `registrarDevolucao`.
- Valores monetários usam `double`; em um sistema real, `BigDecimal` seria mais adequado.
