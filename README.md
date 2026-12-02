# MAKEUP STORE

Sistema desktop para cadastrar, consultar, editar e excluir maquiagens. O programa usa Java Swing na interface e SQLite, acessado por JDBC, para guardar os dados no arquivo `sistema.db`.

Foi organizado para a disciplina de Linguagem de Programação II: quatro classes, sem frameworks, com cada responsabilidade separada.

## Tecnologias

- Java (testado com Java 21; o código usa recursos compatíveis com Java 17 ou superior)
- Java Swing
- SQLite
- JDBC (`DriverManager`, `PreparedStatement`, `ResultSet`)
- Driver [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) 3.47.2.0, já colocado em `lib/sqlite-jdbc.jar`
- Visual Studio Code com a extensão Extension Pack for Java

## Estrutura das pastas

```text
MakeupStore/
├── src/
│   ├── App.java
│   ├── Conexao.java
│   ├── Maquiagem.java
│   └── MaquiagemDAO.java
├── lib/
│   └── sqlite-jdbc.jar
├── bin/
├── .vscode/
│   └── settings.json
├── README.md
└── sistema.db
```

A pasta `bin` recebe os arquivos `.class` depois da compilação. O arquivo `sistema.db` é criado na primeira execução, na pasta do projeto.

## Como configurar o driver SQLite

O driver já está em `lib/sqlite-jdbc.jar`. Ele é o arquivo que ensina o Java a conversar com o SQLite.

O arquivo `.vscode/settings.json` informa à extensão Java do VS Code onde está o código, onde gravar a compilação e qual biblioteca usar:

- `java.project.sourcePaths`: pasta `src`
- `java.project.outputPath`: pasta `bin`
- `java.project.referencedLibraries`: `lib/sqlite-jdbc.jar`

Se o arquivo JAR precisar ser baixado de novo:

1. Crie a pasta `lib`, se ela não existir.
2. Baixe o driver em  
   `https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.47.2.0/sqlite-jdbc-3.47.2.0.jar`
3. Renomeie o arquivo para `sqlite-jdbc.jar` e coloque-o dentro de `lib`.

A classe `Conexao` carrega o driver com `Class.forName("org.sqlite.JDBC")` e abre o banco com `DriverManager.getConnection`. A URL aponta para `sistema.db` na pasta em que o programa foi iniciado.

## Como compilar

Abra o terminal na pasta do projeto (a pasta que contém `src` e `lib`) e execute:

```powershell
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -d bin src\*.java
```

`-encoding UTF-8` preserva os acentos. `-cp` coloca o driver no classpath. `-d bin` envia os `.class` para a pasta `bin`.

No VS Code, com a Extension Pack for Java instalada, abrir a pasta do projeto também compila sozinho, porque o `settings.json` já aponta a biblioteca.

## Como executar

Ainda na pasta do projeto:

```powershell
java -cp "bin;lib\sqlite-jdbc.jar" App
```

No Windows, o separador do classpath é `;`. O comando precisa ser dado na pasta MakeupStore para que `sistema.db` seja criado e lido no lugar certo.

No VS Code, abra `src/App.java` e use o botão **Run** que aparece acima do método `main`.

## O que cada classe faz

### `Maquiagem.java`

Representa uma maquiagem. Guarda os oito atributos do trabalho: `id`, `nome`, `marca`, `tipo`, `cor`, `quantidadeEstoque`, `preco` e `dataValidade`. Oferece construtor vazio, construtor completo, getters e setters. Não acessa o banco e não desenha a tela.

### `Conexao.java`

Abre a conexão JDBC com o SQLite. Se o JAR não estiver no classpath, a mensagem explica o que falta. Cada operação do DAO abre uma conexão, usa e fecha. Para um banco local, isso é simples de acompanhar e suficiente.

### `MaquiagemDAO.java`

Concentra o SQL. Todos os comandos passam por `PreparedStatement`: os valores entram pelos `?`, e não por concatenação de texto. O `try-with-resources` fecha conexão, comando e `ResultSet` mesmo quando ocorre erro.

- `criarTabela()` cria a tabela `maquiagem` se ela ainda não existir. O `id` é `INTEGER PRIMARY KEY AUTOINCREMENT`.
- `cadastrar()` insere nome, marca, tipo, cor, estoque, preço e validade. O ID não vai no `INSERT`, porque o SQLite gera o próximo número.
- `listar()` percorre o `ResultSet` e devolve uma `List` de objetos `Maquiagem`.
- `atualizar()` altera os demais campos apenas da linha cujo `id` foi recebido. O `UPDATE` não coloca o `id` na lista de colunas alteradas.
- `excluir()` apaga a linha daquele `id`.

### `App.java`

Monta a janela Swing, reage aos botões e à seleção da tabela, valida o formulário e chama o DAO. A tabela é um `JTable` com `DefaultTableModel`. O clique em uma linha dispara um `ListSelectionListener`, que copia o registro para os campos e marca o modo de edição. O botão Salvar decide entre cadastrar e atualizar conforme exista ou não um ID em edição.

## As quatro operações

| Operação | O que o usuário faz | O que o sistema faz |
| --- | --- | --- |
| Create | Preenche o formulário e clica em Salvar | Valida os campos e executa `INSERT` |
| Read | Abre o programa ou conclui outra operação | Executa `SELECT` e preenche a `JTable` |
| Update | Clica em uma linha, altera os dados e clica em Salvar | Executa `UPDATE ... WHERE id = ?`, sem trocar o ID |
| Delete | Com uma linha selecionada, clica em Excluir e confirma | Executa `DELETE` e atualiza a tabela |

Depois de cadastrar, editar ou excluir, a tabela é recarregada do banco. Os dados permanecem em `sistema.db` depois que a janela é fechada.

## Validações

O programa não grava o registro enquanto houver erro, e um dado inválido não encerra a janela.

- Nome, marca, tipo e cor são obrigatórios.
- Quantidade precisa ser um inteiro maior ou igual a zero.
- Preço precisa ser um número maior ou igual a zero. `59,90`, `59.90` e `1.234,56` são aceitos.
- A data precisa existir e estar no formato `AAAA-MM-DD`, por exemplo `2027-05-30`.
- Excluir sem uma linha selecionada mostra um aviso.
- A exclusão pede confirmação antes de apagar.

Durante a edição, a faixa do formulário muda de **Novo cadastro** para **Editando o registro**, e o ID original é reenviado só na cláusula `WHERE`.

## Entidade

| Atributo | Tipo no Java | Coluna no SQLite |
| --- | --- | --- |
| id | int | id INTEGER PRIMARY KEY AUTOINCREMENT |
| nome | String | nome TEXT |
| marca | String | marca TEXT |
| tipo | String | tipo TEXT |
| cor | String | cor TEXT |
| quantidadeEstoque | int | quantidade_estoque INTEGER |
| preco | double | preco REAL |
| dataValidade | java.sql.Date | data_validade TEXT (`AAAA-MM-DD`) |

O ID aparece na tabela apenas para consulta. Não existe campo de ID no formulário.
