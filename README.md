# Loja-que-aluga-de-tudo

Sistema desenvolvido em Java com interface gráfica em JavaFX e persistência via JPA para o gerenciamento completo de locação de equipamentos e itens, controle de clientes, contratos de aluguel, cálculo automático de multas e emissão de relatórios em PDF e em CSV.

## Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Arquitetura e Estrutura de Pacotes](#arquitetura-e-estrutura-de-pacotes)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do Banco de Dados](#configuração-do-banco-de-dados)
- [Como Executar o Projeto](#como-executar-o-projeto)
- [Como Executar os Testes](#como-executar-os-testes)
- [Autores](#autores)

## Sobre o Projeto

A **Loja-que-aluga-de-tudo** foi um projeto iniciado na disciplina de Programação 2 e continuado na disciplina de Programação 3. Teve como principal objetivo colocar em prática tudo aquilo visto em sala de aula e nos fez buscar conhecimento muito além do que foi mostrado, contribuindo para aprofundar ainda mais o conhecimento em arquitetura de software, desenvolvimento em equipe, capacidade técnica de desenvolvimento de código em Java, implementação de banco de dados, implementação de padrões de projeto, testes automáticos, testes de integração e análise de qualidade de código.

Tudo isso foi feito baseado em um problema de uma loja fictícia que "aluga de tudo", automatizando o ciclo de vida de empréstimos e aluguéis de qualquer item. O sistema garante a integridade das operações por meio de validações na camada de negócio, assegurando controle de acesso por perfil, regras de atraso de devolução com geração de multa e controle de disponibilidade de itens já alugados.

## Funcionalidades Principais

### Autenticação e Controle de Perfis

- Login validado por e-mail e senha, bloqueando usuários inativos.
- Suporte a três perfis distintos de acesso: **Cliente**, **Funcionário** e **Administrador**.

### Gerenciamento de Usuários

- Cadastro com validação de unicidade de CPF e e-mail.
- Edição de dados cadastrais e desativação lógica, bloqueada caso o cliente possua multas em aberto.
- Busca dinâmica por múltiplos filtros diretamente no banco de dados.

### Gerenciamento de Itens

- Cadastro, consulta, atualização e controle de disponibilidade e estado de conservação dos itens locáveis.

### Contratos de Aluguel

- Abertura de contratos vinculando cliente, item, período previsto e valor da locação.
- Verificação automática de contrato ativo por item para evitar duplicidade de reserva.
- Encerramento de contrato com registro da data efetiva de devolução.

### Controle de Multas

- Geração automática de multa quando a devolução ultrapassa a data prevista no contrato.
- Listagem de multas pendentes, consulta por contrato e baixa/quitação de pagamentos.

### Emissão de Relatórios

- Geração e exportação de relatórios operacionais e gerenciais nos formatos PDF e CSV.

## Arquitetura e Estrutura de Pacotes

O projeto segue uma arquitetura em camadas, separando interface gráfica, regras de negócio, acesso a dados e entidades:

```text
src/
├── main/
│   ├── java/
│   │   ├── entidades/        # Modelos de entidades do sistema (Usuario, Cliente, Funcionario, Administrador, Item, ContratoAluguel, Multa)
│   │   ├── repositories/     # Interfaces DAO e implementações JPA
│   │   ├── business/cruds/   # Camada de regras de negócio (GerenciamentoUsuarios, GerenciamentoItens, GerenciamentoContratos, GerenciamentoMultas, etc.)
│   │   └── apresentacao/fx/  # Controladores JavaFX e lógica de telas
│   └── resources/
│       ├── META-INF/
│       │   └── persistence.xml # Configurações de conexão JPA / Hibernate
│       └── apresentacao/fx/    # Arquivos FXML e estilos da interface gráfica JavaFX
└── test/
    └── java/
        ├── business/cruds/   # Testes unitários das regras de negócio (JUnit 5)
        └── support/          # Repositórios Fake em memória para isolamento dos testes
```

## Tecnologias Utilizadas

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Interface Gráfica | JavaFX versão: 21 |
| Persistência / ORM | Jakarta Persistence (JPA) / Hibernate |
| Banco de Dados | PostgreSQL 18.7 |
| Geração de Relatórios | lowagie e exportação em CSV |
| Testes Automatizados | JUnit 5 |
| Gerenciador de Dependências | Maven |

## Pré-requisitos

Antes de iniciar, certifique-se de ter instalado em sua máquina:

- JDK (Java Development Kit) versão 21 de preferência configurado na variável de ambiente `JAVA_HOME`.
- Servidor de Banco de Dados PostgreSQL.
- IDE Java de sua preferência (IntelliJ IDEA, Eclipse ou VS Code com Extension Pack for Java) ou Maven instalado.

## Configuração do Banco de Dados

1. Crie um banco de dados vazio no seu SGBD:

2. Abra o arquivo `src/main/resources/META-INF/persistence.xml` (ou `src/META-INF/persistence.xml`) e ajuste as propriedades de conexão conforme o seu ambiente:

   ```xml
   <property name="jakarta.persistence.jdbc.driver" value="[com.mysql.cj.jdbc.Driver / org.postgresql.Driver]" />
   <property name="jakarta.persistence.jdbc.url" value="[jdbc:postgresql://localhost:5432/sistema_locacao]" />
   <property name="jakarta.persistence.jdbc.user" value="[seu_usuario]" />
   <property name="jakarta.persistence.jdbc.password" value="[sua_senha]" />
   <property name="hibernate.hbm2ddl.auto" value="update" />
   ```

> **Nota:** Com `hibernate.hbm2ddl.auto` definido como `update`, as tabelas das entidades são criadas e atualizadas automaticamente na primeira execução.

## Como Executar o Projeto

### Via Maven (se o projeto utilizar `pom.xml`)

1. Clone o repositório:

   ```bash
   git clone "https://github.com/EricF3lix/ProjetoP3.git"
   cd Loja-que-aluga-de-tudo
   ```

2. Compile e execute a aplicação:

   ```bash
   mvn clean javafx:run
   ```

### Via IDE (IntelliJ / Eclipse / VS Code)

1. Importe o projeto na sua IDE.
2. Caso utilize o JavaFX SDK manualmente, adicione os argumentos de VM na configuração de execução (*Run Configurations*):

   ```text
   --module-path /caminho/para/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```

3. Localize a classe principal da aplicação (Main) e execute-a.

## Como Executar os Testes

A suíte de testes unitários valida as regras de negócio de forma isolada, utilizando implementações em memória (`FakeUsuarioRepositorio`, `FakeContratoRepositorio`, `FakeMultaRepositorio`, `FakeItemRepositorio`) sem necessidade de conexão ativa com o banco de dados.

**Via Maven:**

```bash
mvn test
```

**Via IDE:** clique com o botão direito sobre a pasta `src/test/java` e selecione **Run All Tests**.

## Padrões de Commit

O projeto utilizou prefixos baseados na convenção [Conventional Commits](https://www.conventionalcommits.org/pt-br/) para identificar o tipo de cada alteração:

| Prefixo | Quando usar | Exemplo |
|---|---|---|
| `feat` | Adição de uma nova funcionalidade | `feat: adiciona exportação de relatórios em CSV` |
| `fix` | Correção de um erro | `fix: corrige cálculo da multa por atraso` |
| `refactor` | Reorganização do código sem mudar o comportamento | `refactor: simplifica validação de usuários` |

## Autores

- [Eric Felix Pinto](https://github.com/EricF3lix)
- [Yan Alves Viana Neves](https://github.com/yan-dhsk)
- [Vinícius Meneses da Silva](https://github.com/viniciusmeneses-tech)
- [Luciu's Gabriel Venceslau De Vasconcelos](https://github.com/GabrielVascon079)
