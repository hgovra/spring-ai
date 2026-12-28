# spring-ai
## Consultar saldo por voz

`GET /saldo` retorna um MP3 (`audio/mpeg`) com voz gerada por inteligência artificial.
O saldo é a soma das entradas menos a soma das saídas de todas as operações cadastradas.
Se a lista estiver vazia ou as somas forem iguais, a mensagem será “Seu saldo está zerado”.
Para um saldo de -R$ 10,50, será “Você está devendo dez reais e cinquenta centavos”.

Com a aplicação e o MySQL em execução, configure no Postman o método GET e a URL
`http://localhost:8080/saldo`. Use **Send and Download** e salve como `saldo.mp3`.
No PowerShell, uma alternativa é executar

```powershell
curl.exe --fail --output saldo.mp3 http://localhost:8080/saldo
```

A rota funciona sem o perfil `diagnostico`. Cada consulta bem-sucedida usa uma chamada
paga via Chat Completions. A propriedade `app.saldo.audio.model` define o modelo de voz (padrão `gpt-audio-1.5`). Para alterá-lo, configure `APP_SALDO_AUDIO_MODEL` e reinicie a aplicação. Escolha um modelo compatível com saída de áudio MP3. A aplicação precisa de
`OPENAI_API_KEY` com acesso ao modelo. O prompt contém a instrução de leitura e a frase
do saldo, sem a lista de transações. Se o cliente tiver interface própria, informe ao
usuário que a voz é gerada por IA antes de reproduzir o arquivo.

O serviço retorna 503 se a integração falhar com uma exceção do SDK, se faltar áudio
ou se o texto retornado divergir da frase esperada depois da normalização.
Essa conferência textual não verifica a pronúncia da gravação.

## Integração com IA

Os componentes em `infrastructure.ai` definem três contratos. O Spring injeta as
implementações do pacote `infrastructure.ai.openai` por meio dos construtores.

| Contrato | Implementação | Responsabilidade |
|---|---|---|
| `TranscritorAudio` | `OpenAiTranscritorAudio` | Transcrever a gravação recebida |
| `InterpretadorOperacao` | `OpenAiInterpretadorOperacao` | Extrair os campos da operação |
| `SintetizadorVoz` | `OpenAiSintetizadorVoz` | Gerar o MP3 de uma frase |

`InstrucoesInterpretacao` monta o prompt com as categorias do domínio.
`NarradorSaldo` usa `FraseSaldo` para preparar o texto e pede ao sintetizador que o leia.
Para trocar de fornecedor, implemente os contratos necessários, ajuste o starter e as
propriedades e mantenha uma implementação ativa para cada contrato.

### Falhas na geração de voz

Em `GET /saldo`, o adapter compara a frase enviada com o texto que acompanha o áudio.
A comparação ignora caixa, espaços repetidos e pontuação. “Cem reais” e “100 reais”
divergem porque a comparação é textual. A aplicação não retranscreve o MP3.

Se o resultado, o áudio ou a transcrição estiverem ausentes, ou se a transcrição
divergir, o adapter lança `ServicoIaIndisponivelException` com a causa específica.
O mesmo tipo de exceção preserva falhas do SDK capturadas pelos adapters.
O `ApiExceptionHandler` registra a causa e devolve HTTP 503 sem enviar o MP3.
Na transcrição de um arquivo de entrada, uma rejeição por requisição inválida
recebe tratamento próprio e retorna HTTP 400.
