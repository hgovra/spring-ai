package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.OpenAIException;
import dio.spring.speech.infrastructure.ai.InstrucoesInterpretacao;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.OperacaoInterpretada;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class OpenAiInterpretadorOperacao implements InterpretadorOperacao {
    private final ChatClient chatClient;

    public OpenAiInterpretadorOperacao(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(InstrucoesInterpretacao.criar())
                .build();
    }

    @Override
    public OperacaoInterpretada interpretar(String texto) {
        try {
            return chatClient.prompt()
                    .user(texto)
                    .call()
                    .entity(OperacaoInterpretada.class);
        } catch (OpenAIException e) {
            throw new ServicoIaIndisponivelException(e);
        }
    }
}
