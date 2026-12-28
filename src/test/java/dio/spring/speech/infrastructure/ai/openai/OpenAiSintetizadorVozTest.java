package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.OpenAIIoException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpenAiSintetizadorVozTest {
    private static final String TEXTO = "Seu saldo é de cem reais.";
    private final ChatModel modelo = mock(ChatModel.class);
    private final OpenAiSintetizadorVoz sintetizador = new OpenAiSintetizadorVoz(modelo, "modelo-de-teste");
    private final byte[] audio = {1, 2, 3};

    private void simularResposta(String transcricao, byte[] dados) {
        var media = Media.builder().mimeType(MediaType.parseMediaType("audio/mp3"))
                .data(new ByteArrayResource(dados)).build();
        var mensagem = AssistantMessage.builder().content(transcricao).media(List.of(media)).build();
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
    }

    @Test
    void solicitaMp3EAceitaVariacoesDeCaixaEspacoEPontuacao() {
        simularResposta("SEU saldo é de   cem reais!", audio);

        assertArrayEquals(audio, sintetizador.sintetizar(TEXTO));

        var enviado = ArgumentCaptor.forClass(Prompt.class);
        verify(modelo).call(enviado.capture());
        var prompt = enviado.getValue();
        assertTrue(prompt.getContents().endsWith(TEXTO));
        var opcoes = assertInstanceOf(OpenAiChatOptions.class, prompt.getOptions());
        assertEquals("modelo-de-teste", opcoes.getModel());
        assertEquals(List.of("text", "audio"), opcoes.getOutputModalities());
        assertEquals(OpenAiChatOptions.AudioParameters.AudioResponseFormat.MP3, opcoes.getOutputAudio().format());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Seu saldo é de dez reais.", "Seu saldo é de 100 reais.", "Você está devendo cem reais."})
    void rejeitaTranscricaoDivergente(String transcricao) {
        simularResposta(transcricao, audio);
        verificarFalha("diverge");
    }

    @Test
    void rejeitaResultadoAusente() {
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of()));
        verificarFalha("resultado");
    }

    @Test
    void rejeitaRespostaSemAudio() {
        var mensagem = new AssistantMessage(TEXTO);
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
        verificarFalha("não contém áudio");
    }

    @Test
    void rejeitaAudioVazio() {
        simularResposta(TEXTO, new byte[0]);
        verificarFalha("vazio");
    }

    @Test
    void rejeitaTranscricaoAusente() {
        simularResposta("", audio);
        verificarFalha("não contém a transcrição");
    }

    private void verificarFalha(String motivo) {
        var erro = assertThrows(ServicoIaIndisponivelException.class, () -> sintetizador.sintetizar(TEXTO));
        assertInstanceOf(IllegalStateException.class, erro.getCause());
        assertTrue(erro.getCause().getMessage().contains(motivo));
    }

    @Test
    void falhaDeConexaoPreservaCausa() {
        var causa = new OpenAIIoException("Falha simulada", new IOException());
        when(modelo.call(any(Prompt.class))).thenThrow(causa);
        var erro = assertThrows(ServicoIaIndisponivelException.class, () -> sintetizador.sintetizar(TEXTO));
        assertSame(causa, erro.getCause());
    }
}
