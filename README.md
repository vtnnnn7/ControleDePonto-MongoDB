# Controle de Ponto — MongoDB

Sistema de console em **Java** com banco **MongoDB** (banco não relacional) para controle de funcionários e de seus registros de ponto. Trabalho da **C3** da disciplina de **Banco de Dados** (FAESA, 2026/2, Prof. Howard Roatti).

Este projeto é a evolução do trabalho da C2, que usava MySQL: [vtnnnn7/ControleDePonto](https://github.com/vtnnnn7/ControleDePonto). O mesmo tema e os mesmos dados agora vivem em **coleções de documentos**, e o projeto inclui um script que **migra** os dados do banco relacional para o MongoDB.

## Integrantes

- Tiago Campos
- Victor Bussular
- Ingrid Junger

## Vídeo de demonstração

https://youtube.com/shorts/9LvUOxNHKzc?si=NTEhOM0fqxnuQFLn

## Funcionalidades

O programa abre com uma tela inicial (nome do sistema, integrantes e **quantidade de documentos de cada coleção**) e exibe o menu principal:

| Opção | O que faz |
|-------|-----------|
| 1 - Relatórios | Três relatórios com o pipeline de agregação (veja abaixo) |
| 2 - Inserir documentos | Cadastra funcionário ou registra ponto (vários em sequência) |
| 3 - Remover documentos | Remove funcionário ou registro de ponto, com confirmação |
| 4 - Atualizar documentos | Altera funcionário ou registro de ponto (Enter mantém o valor atual) e mostra o documento já atualizado |
| 0 - Sair | Encerra o programa |

Detalhes:

- **Remoção com referência:** o MongoDB não tem chave estrangeira. Ao remover um funcionário, o programa consulta a coleção `registro_ponto`; se houver documentos que o referenciam, informa a quantidade e pergunta se deseja excluí-los junto. Se o usuário recusar, nada é removido.
- **Inserção com referência:** ao registrar um ponto, o programa confere se o funcionário existe.
- O CPF é único (índice único); CPF repetido é recusado com mensagem clara.
- Registro de ponto tem tipo `ENTRADA` ou `SAIDA`; a data/hora é digitada (`dd/MM/aaaa HH:mm`) ou, com Enter, usa o momento atual.
- Relatórios:
  1. **Junção (`$lookup`)**: cada registro de ponto com nome e cargo do funcionário.
  2. **Agrupamento (`$group`)**: quantidade de pontos por tipo, com o primeiro e o último horário.
  3. **`$group` + `$lookup`**: total de pontos por funcionário, com o nome dele.

## Modelo de dados

Duas coleções relacionadas por **referência** (um funcionário possui vários registros de ponto). O diagrama relacional está em [`diagrama_relacional.png`](diagrama_relacional.png) / [`diagrama_relacional.pdf`](diagrama_relacional.pdf).

```
funcionario                         registro_ponto
-----------                         --------------
_id      : int  (era id)            _id            : int  (era id)
nome     : string                   funcionario_id : int  -> funcionario._id
cpf      : string  (único)          data_hora      : date
cargo    : string                   tipo           : "ENTRADA" | "SAIDA"
salario  : number
```

Mapeamento do relacional para o MongoDB:

| Relacional (C2) | MongoDB (C3) |
|-----------------|--------------|
| tabela `funcionario` | coleção `funcionario` |
| tabela `registro_ponto` | coleção `registro_ponto` |
| `id` (chave primária) | `_id` (inteiro) |
| `funcionario_id` (chave estrangeira) | `funcionario_id` (referência; integridade feita pelo programa) |
| `UNIQUE (cpf)` | índice único em `cpf` |
| `DATETIME` | `Date` |
| `JOIN` | `$lookup` |
| `GROUP BY` | `$group` |

## Estrutura do projeto

```
ControleDePonto-Mongo/
├── src/com/controleponto/
│   ├── Main.java                          menu e tela inicial
│   ├── model/                             Funcionario, RegistroPonto
│   ├── controller/                        operações de cada coleção
│   ├── reports/Relatorios.java            relatórios ($lookup e $group)
│   ├── scripts/CriarColecoes.java         script de criação das coleções
│   ├── scripts/MigrarRelacionalParaMongo.java   script de migração
│   └── utils/                             Conexao, Entrada
├── migracao/                              SQL do banco relacional de origem
├── lib/                                   .jar das bibliotecas
├── compilar.sh  criar_colecoes.sh  migrar.sh  executar.sh
└── diagrama_relacional.png / .pdf
```

As consultas são escritas com documentos BSON nativos (`org.bson.Document`), na mesma sintaxe dos comandos do MongoDB. O driver oficial é usado apenas para enviar os comandos; não há ODM nem biblioteca que facilite as operações.

## Como executar (Linux)

### 1. Pré-requisitos

- **Java 17 ou superior** (`java -version`)
- **MongoDB** em execução na porta padrão 27017. Instalação: <https://www.mongodb.com/docs/manual/administration/install-on-linux/>. Depois: `sudo systemctl start mongod`.

### 2. Baixar o projeto

```bash
git clone https://github.com/vtnnnn7/ControleDePonto-MongoDB.git
cd ControleDePonto-MongoDB
```

### 3. Colocar as bibliotecas em `lib/`

Baixe do [Maven Central](https://central.sonatype.com/) os seguintes `.jar` (todos da **mesma versão**, por exemplo 5.2.x) e coloque em `lib/`:

- `mongodb-driver-sync`
- `mongodb-driver-core`
- `bson`
- `bson-record-codec` (necessário nas versões 5.x)

Só para a migração, coloque também o driver JDBC do banco de origem: `mysql-connector-j` (MySQL) ou `ojdbc` (Oracle).

### 4. Compilar

```bash
./compilar.sh
```

### 5. Criar as coleções

```bash
./criar_colecoes.sh
```

Cria `funcionario` e `registro_ponto` com validação de esquema (`$jsonSchema`), o índice único do CPF e o índice de `funcionario_id`. Se já existirem, nada é apagado. Para recriar do zero (**apaga os dados**): `./criar_colecoes.sh --recriar`.

### 6. (Opcional) Migrar os dados do banco relacional

Com o banco do trabalho C2 no ar (o script [`migracao/script_controle_ponto.sql`](migracao/script_controle_ponto.sql) recria a estrutura; [`migracao/dados_exemplo.sql`](migracao/dados_exemplo.sql) traz dados fictícios de teste):

```bash
export DB_SENHA='senha_do_usuario'
./migrar.sh
```

Padrões: `REL_URL=jdbc:mysql://localhost:3306/controle_ponto` e `REL_USER=Vtn`. Para outro banco, defina as variáveis, por exemplo `REL_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1`. O script pode ser executado várias vezes sem duplicar documentos.

### 7. Executar

```bash
./executar.sh
```

### Configuração do MongoDB

| Variável | Padrão |
|----------|--------|
| `MONGO_URI` | `mongodb://localhost:27017` |
| `MONGO_DB` | `controle_ponto` |

## Problemas comuns

| Mensagem | Causa e solução |
|----------|-----------------|
| `Nenhum .jar em lib/` | Faltou o passo 3. |
| `Timed out after 30000 ms while waiting for a server` | O MongoDB não está rodando: `sudo systemctl start mongod`. |
| `Document failed validation` | Dado fora do esquema (por exemplo tipo diferente de ENTRADA/SAIDA). |
| `Erro na migração: No suitable driver` | Falta o driver JDBC do banco de origem em `lib/`. |
| `Access denied` na migração | `DB_SENHA` ou `REL_USER` incorretos. |
