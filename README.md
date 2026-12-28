# Controle financeiro por voz com Spring AI

API REST de finanças pessoais que registra entradas e saídas a partir de comandos de voz e responde o saldo em áudio.

Você envia uma gravação dizendo "gastei quarenta e dois reais no almoço". A API transcreve o áudio, identifica o tipo, a categoria, a descrição e o valor, valida esses dados e salva a operação no banco.

Projeto desenvolvido para o desafio final de Spring AI do bootcamp [Itaú - Java com Inteligência Artificial](https://web.dio.me/track/itau-java-com-inteligencia-artificial) da DIO.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Como testar o fluxo principal](#como-testar-o-fluxo-principal)
- [Endpoints](#endpoints)
- [Arquitetura](#arquitetura)
- [Melhorias implementadas](#melhorias-implementadas)
- [Testes automatizados](#testes-automatizados)
- [Limitações conhecidas](#limitações-conhecidas)
- [O que aprendi](#o-que-aprendi)

## Funcionalidades

- Registrar uma operação enviando um arquivo de áudio
- Registrar uma operação enviando JSON, sem usar IA
- Listar operações, com filtros opcionais por tipo e categoria
- Consultar uma operação pelo ID
- Ouvir o saldo atual em um arquivo MP3

## Tecnologias

| Tecnologia | Uso no projeto |
|---|---|
| Java 25 e Gradle | Linguagem e build |
| Spring Boot 4.2 | Base da aplicação e API REST |
| Spring AI 2.1 | Integração com os modelos da OpenAI |
| Spring Data JPA e MySQL | Persistência |
| Spring HATEOAS | Links nas respostas |
| Docker Compose | Banco de dados local |
| JUnit e H2 | Testes automatizados |

Modelos usados, configurados no `application.properties`:

| Etapa | Modelo | Propriedade |
|---|---|---|
| Transcrição do áudio | `gpt-transcribe` | `spring.ai.openai.audio.transcription.model` |
| Interpretação do texto | `gpt-5.4-mini` | `spring.ai.openai.chat.model` |
| Narração do saldo | `gpt-audio-1.5` | `app.saldo.audio.model` |

## Como executar

### Pré-requisitos

- JDK 25
- Docker em execução
- Uma chave de API da OpenAI com acesso aos modelos acima

> As chamadas à OpenAI são pagas. Cada operação por áudio usa a transcrição e a interpretação, e cada consulta de saldo gera uma narração.

### Passo a passo

1. Clone o repositório:

   ```bash
   git clone https://github.com/hgovra/spring-ai.git
   cd spring-ai
   ```

2. Defina a chave da OpenAI como variável de ambiente.

   Linux ou macOS:

   ```bash
   export OPENAI_API_KEY="sua-chave"
   ```

   Windows (PowerShell):

   ```powershell
   $env:OPENAI_API_KEY="sua-chave"
   ```

3. Inicie a aplicação.

   Linux ou macOS:

   ```bash
   ./gradlew bootRun
   ```

   Windows:

   ```powershell
   .\gradlew.bat bootRun
   ```

O Spring Boot lê o `compose.yaml` e sobe o MySQL automaticamente. A API fica disponível em `http://localhost:8080`, e o banco, na porta `3307`.

## Como testar o fluxo principal

Os comandos abaixo usam `curl`. No PowerShell, troque por `curl.exe`. Se preferir, use o Postman ou o Insomnia.

**1. Grave um áudio** com uma única operação, por exemplo: "Gastei quarenta e dois reais no almoço". O arquivo pode ter até 10 MB.

**2. Envie a gravação** no campo `arquivo`:

```bash
curl -F "arquivo=@almoco.mp3" http://localhost:8080/operacoes/audio
```

A resposta é `201 Created`, com a operação salva:

```json
{
  "id": "3f2a9c1e-5b7d-4c1a-9e20-7d1f0b6a8c34",
  "tipo": "SAIDA",
  "categoria": "ALIMENTACAO",
  "descricao": "Almoço",
  "valor": 42.00,
  "_links": {
    "self": {
      "href": "http://localhost:8080/operacoes/3f2a9c1e-5b7d-4c1a-9e20-7d1f0b6a8c34"
    },
    "operacoes": {
      "href": "http://localhost:8080/operacoes"
    }
  }
}
```

**3. Confira a listagem:**

```bash
curl "http://localhost:8080/operacoes?tipo=SAIDA"
```

**4. Ouça o saldo:**

```bash
curl --fail --output saldo.mp3 http://localhost:8080/saldo
```

Se essa for a única operação cadastrada, o áudio dirá: "Você está devendo quarenta e dois reais".

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/operacoes/audio` | Cria uma operação a partir de um áudio (`multipart/form-data`, campo `arquivo`) |
| `POST` | `/operacoes` | Cria uma operação a partir de JSON |
| `GET` | `/operacoes` | Lista as operações. Aceita os filtros opcionais `tipo` e `categoria` |
| `GET` | `/operacoes/{id}` | Consulta uma operação |
| `GET` | `/saldo` | Devolve o saldo narrado em MP3 (`audio/mpeg`) |

### Criar uma operação com JSON

```json
{
  "tipo": "ENTRADA",
  "categoria": "SALARIO",
  "descricao": "Salário de dezembro",
  "valor": 5000.00
}
```

`descricao` é opcional. A categoria precisa pertencer ao tipo informado:

| Tipo | Categorias |
|---|---|
| `SAIDA` | `ALIMENTACAO`, `TRANSPORTE`, `LAZER`, `SAUDE`, `EDUCACAO`, `OUTROS` |
| `ENTRADA` | `SALARIO`, `TESOURO_DIRETO`, `RENDA_FIXA`, `RENDA_VARIAVEL` |

### Erros

Os erros seguem o formato Problem Details (RFC 9457):

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "SALARIO não é categoria de SAIDA",
  "instance": "/operacoes"
}
```

| Status | Quando acontece |
|---|---|
| `400` | Dados inválidos, áudio vazio, sem fala ou em formato não aceito, ou operação que não pôde ser interpretada |
| `404` | Operação não encontrada |
| `503` | Falha no serviço de IA |

### Endpoints de diagnóstico

Duas rotas executam cada etapa da IA isoladamente. Elas só existem com o perfil `diagnostico` ativo:

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/audios/transcrever` | Devolve apenas o texto do áudio (campo `arquivo`) |
| `POST` | `/interpretacoes` | Recebe um texto (`text/plain`) e devolve os campos interpretados, sem salvar |

```bash
./gradlew bootRun --args="--spring.profiles.active=diagnostico"
```

## Arquitetura

O código é dividido em três camadas, e as dependências apontam sempre para o domínio:

```text
src/main/java/dio/spring/speech
├── domain            Regras de negócio e contrato do repositório
├── application       Casos de uso
└── infrastructure
    ├── ai            Contratos de IA, prompt e texto do saldo
    │   └── openai    Implementações com a OpenAI
    ├── config        Registro dos casos de uso como beans
    ├── http          Controllers, validação e tratamento de erros
    └── persistence   Entidade JPA e adapter do repositório
```

### Fluxo de um comando de voz

```mermaid
flowchart LR
    A[Áudio] --> B[Transcrição]
    B --> C[Interpretação]
    C --> D[Validação]
    D --> E[Caso de uso]
    E --> F[(MySQL)]
```

A IA participa apenas da transcrição e da interpretação. Depois disso, a operação segue o mesmo caminho de uma criação por JSON, com as mesmas regras.

### Fluxo do saldo

A aplicação soma as entradas, subtrai as saídas e escreve a frase por extenso em Java. O modelo só lê essa frase em voz alta: ele não calcula nada e não recebe a lista de operações.

Antes de devolver o MP3, a aplicação compara o texto que acompanha o áudio com a frase enviada. Se forem diferentes, a resposta é `503`, para não entregar um valor errado.

## Melhorias implementadas

### Structured Output no lugar de Tool Calling

O projeto base usa Tool Calling, em que o modelo escolhe qual função executar. Aqui, o modelo devolve um objeto Java tipado, e o código decide o que fazer com ele.

Escolhi esse caminho porque cada endpoint tem um objetivo definido: `/operacoes/audio` sempre cria uma operação. Assim, o fluxo fica previsível, e nada é salvo sem passar pela validação. O Tool Calling seria mais indicado para um assistente único, capaz de decidir entre registrar, listar ou consultar o saldo.

### Validação do que a IA interpretou

A resposta do modelo é tratada como entrada de usuário. Se faltar o valor ou o tipo, ou se a categoria não combinar com o tipo, a operação é recusada. A exceção é uma saída sem categoria, que é salva como `OUTROS`.

### Saldo narrado

O endpoint `/saldo` é uma consulta nova, com cálculo e texto feitos pela aplicação.

### Fornecedor de IA desacoplado

O restante do código depende de três interfaces, e não da OpenAI:

| Interface | Responsabilidade |
|---|---|
| `TranscritorAudio` | Converter áudio em texto |
| `InterpretadorOperacao` | Extrair os dados da operação |
| `SintetizadorVoz` | Converter texto em áudio |

Para trocar de fornecedor, é preciso criar novas implementações e ajustar o starter e as propriedades. O domínio, os casos de uso e os controllers não mudam.

### Outras melhorias

- Lista de categorias do prompt gerada a partir dos enums do domínio
- Erros padronizados, com falhas da IA separadas dos erros do cliente
- Links HATEOAS nas respostas de operações
- Rotas de diagnóstico ocultas por padrão

## Testes automatizados

```bash
./gradlew test
```

No Windows, use `.\gradlew.bat test`. Os testes não precisam de Docker nem de chave da OpenAI: as chamadas à IA são simuladas, e o contexto da aplicação usa o H2 em memória.

Eles cobrem os endpoints, os cenários de falha da IA, a frase do saldo por extenso, a conversão entre domínio e banco e a ativação das rotas de diagnóstico.

## Limitações conhecidas

- A API não tem autenticação e foi feita para uso local. Publicada assim, qualquer pessoa poderia consumir os créditos da OpenAI.
- Cada áudio deve conter uma única operação.
- Por voz, só é possível criar operações. A listagem e o saldo usam rotas próprias.
- O saldo considera todas as operações, sem filtro por tipo, categoria ou período.
- A listagem não tem paginação.

## O que aprendi

- Expandi o projeto para cadastrar tanto despesas quanto recebimento de valores. Cada tipo de operação possui um conjunto próprio e distinto de categorias que a aplicação tentará preencher automaticamente com ajuda do modelo, ou lançar erro caso não seja possível. Na consulta de saldo, as receitas são somadas e as despesas subtraídas, e o resultado é retornado tanto em texto quanto em áudio, em um texto natural, não em frases mecânicas como "seu saldo é cinquenta reais negativos".
- Optei por utilizar **Structured Output** no lugar de **Tool Calling**, pois esta solução, além de atender melhor ao requisito de salvar operações com dados devidamente formatados no banco de dados, é mais econômica no uso dos fundos disponíveis para a API.
- Da mesma forma, passar para o modelo de geração de áudio a **String** da frase já devidamente construída no Java tende a gerar respostas mais previsíveis e diminui o gasto de créditos da API, embora a resposta ainda precise ser validada no retorno.
- A implementação de classes específicas da OpenAI foi desacoplada para uma camada própria, a fim de permitir futuras implementações de modelos adicionais de forma mais simples.
- Os modelos utilizados pelo professor serão descontinuados pela OpenAI no começo de 2027. Utilizei outros da mesma provedora no lugar.
- Todos os erros possíveis foram tratados, incluindo os específicos da fornecedora dos modelos.
- Os valores monetários foram todos tratados como **BigDecimal**, que é uma implementação plenamente funcional com MySQL e que, neste projeto, não precisa ser enviada para um Front-End executando operações matemáticas com JavaScript.
- Como exercício em boas práticas, implementei **HATEOAS** nas respostas em JSON, facilitando a navegação entre os recursos da API.
- A cobertura de **testes unitários** é de 95%. Não foram implementados testes de integração para este projeto.
