package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.OpenAIIoException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpenAiInterpretadorOperacaoTest {

    @Test
    void falhaDeConexaoPreservaCausa() {
        var modelo = mock(ChatModel.class);

        when(modelo.getOptions())
                .thenReturn(ChatOptions.builder().build());

        var interpretador = new OpenAiInterpretadorOperacao(
                ChatClient.builder(modelo)
        );

        var causa = new OpenAIIoException(
                "Falha simulada.",
                new IOException()
        );

        when(modelo.call(any(Prompt.class)))
                .thenThrow(causa);

        var erro = assertThrows(
                ServicoIaIndisponivelException.class,
                () -> interpretador.interpretar(
                        "Gastei cinquenta reais"
                )
        );

        assertSame(causa, erro.getCause());
    }
}
