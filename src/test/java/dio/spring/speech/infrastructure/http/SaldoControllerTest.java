package dio.spring.speech.infrastructure.http;

import com.openai.errors.OpenAIIoException;
import dio.spring.speech.application.ConsultarSaldoUseCase;
import dio.spring.speech.domain.*;
import dio.spring.speech.infrastructure.ai.NarradorSaldo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SaldoControllerTest {
    private static final String MODELO_AUDIO = "modelo-de-teste";
    private final OperacaoRepository repository = mock(OperacaoRepository.class);
    private final ChatModel modelo = mock(ChatModel.class);
    private final byte[] audio = {1, 2, 3};
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        var controller = new SaldoController(new ConsultarSaldoUseCase(repository), new NarradorSaldo(modelo, MODELO_AUDIO));
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    private void simularVoz(String frase) {
        var media = Media.builder().mimeType(MediaType.parseMediaType("audio/mp3"))
                .data(new ByteArrayResource(audio)).build();
        var mensagem = AssistantMessage.builder().content(frase).media(List.of(media)).build();
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "100.00 | Seu saldo é de sessenta reais e cinquenta centavos.",
            "39.50 | Seu saldo está zerado.",
            "20.00 | Você está devendo dezenove reais e cinquenta centavos."
    })
    void calculaTodasAsOperacoesEEnviaSoAFrase(String entrada, String frase) throws Exception {
        when(repository.findAll()).thenReturn(List.of(
                Operacao.criar(Tipo.ENTRADA, Categoria.porNome("SALARIO"), "Privado", new BigDecimal(entrada)),
                Operacao.criar(Tipo.SAIDA, Categoria.porNome("LAZER"), null, new BigDecimal("30.00")),
                Operacao.criar(Tipo.SAIDA, Categoria.porNome("OUTROS"), null, new BigDecimal("9.50"))));
        simularVoz(frase);

        mvc.perform(get("/saldo").accept("audio/mpeg"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().contentType("audio/mpeg"))
                .andExpect(content().bytes(audio));

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
        var enviado = ArgumentCaptor.forClass(Prompt.class);
        verify(modelo).call(enviado.capture());
        var prompt = enviado.getValue();
        assertTrue(prompt.getContents().endsWith(frase));
        assertFalse(prompt.getContents().contains("Privado"));
        var opcoes = (OpenAiChatOptions) prompt.getOptions();
        assertEquals(MODELO_AUDIO, opcoes.getModel());
        assertEquals(OpenAiChatOptions.AudioParameters.AudioResponseFormat.MP3, opcoes.getOutputAudio().format());
    }

    @Test
    void semOperacoesInformaSaldoZerado() throws Exception {
        when(repository.findAll()).thenReturn(List.of());
        simularVoz("Seu saldo está zerado!");
        mvc.perform(get("/saldo")).andExpect(status().isOk()).andExpect(content().bytes(audio));
    }

    @Test
    void rejeitaTranscricaoDivergente() throws Exception {
        when(repository.findAll()).thenReturn(List.of());
        simularVoz("Você está devendo cem reais.");
        mvc.perform(get("/saldo")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void semAudioRetorna503() throws Exception {
        var mensagem = new AssistantMessage("Seu saldo está zerado.");
        when(modelo.call(any(Prompt.class))).thenReturn(new ChatResponse(List.of(new Generation(mensagem))));
        mvc.perform(get("/saldo")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void falhaDeConexaoRetorna503() throws Exception {
        when(modelo.call(any(Prompt.class))).thenThrow(new OpenAIIoException("Falha simulada", new IOException()));
        mvc.perform(get("/saldo")).andExpect(status().isServiceUnavailable());
    }
}
