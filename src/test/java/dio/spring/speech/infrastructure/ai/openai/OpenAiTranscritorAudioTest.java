package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.BadRequestException;
import com.openai.errors.OpenAIIoException;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import org.junit.jupiter.api.Test;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.ByteArrayResource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpenAiTranscritorAudioTest {

    private final TranscriptionModel modelo = mock(TranscriptionModel.class);
    private final OpenAiTranscritorAudio transcritor = new OpenAiTranscritorAudio(modelo);
    private final ByteArrayResource audio = new ByteArrayResource(new byte[]{1});

    @Test
    void falhaDeConexaoPreservaCausa() {
        var causa = new OpenAIIoException(
                "Falha simulada.",
                new IOException()
        );

        when(modelo.transcribe(audio))
                .thenThrow(causa);

        var erro = assertThrows(
                ServicoIaIndisponivelException.class,
                () -> transcritor.transcrever(audio)
        );

        assertSame(causa, erro.getCause());
    }

    @Test
    void audioRejeitadoGeraErroDeNegocio() {
        when(modelo.transcribe(audio))
                .thenThrow(mock(BadRequestException.class));

        var erro = assertThrows(
                RegraDeNegocioException.class,
                () -> transcritor.transcrever(audio)
        );

        assertTrue(erro.getMessage().contains("formato"));
    }
}
