package dio.spring.speech.infrastructure.ai;

import com.openai.errors.OpenAIException;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions.AudioParameters;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class NarradorSaldo {
    private final ChatModel modelo;
    private final String modeloAudio;

    public NarradorSaldo(
            ChatModel modelo,
            @Value("${app.saldo.audio.model}") String modeloAudio
    ) {
        this.modelo = modelo;
        this.modeloAudio = modeloAudio;
    }

    public byte[] narrar(BigDecimal saldo) {
        String frase = FraseSaldo.criar(saldo);
        var opcoes = OpenAiChatOptions.builder()
                .model(modeloAudio)
                .outputModalities(List.of("text", "audio"))
                .outputAudio(new AudioParameters(AudioParameters.Voice.NOVA,
                        AudioParameters.AudioResponseFormat.MP3))
                .build();
        var prompt = new Prompt("Leia somente a frase a seguir, palavra por palavra, "
                + "em português do Brasil, com voz natural. Não acrescente nada.\n" + frase, opcoes);
        try {
            var resposta = modelo.call(prompt);
            if (resposta == null || resposta.getResult() == null) {
                throw falhaDeAudio();
            }
            var mensagem = resposta.getResult().getOutput();
            if (!normalizar(frase).equals(normalizar(mensagem.getText()))
                    || mensagem.getMedia().isEmpty()) {
                throw falhaDeAudio();
            }
            byte[] audio = mensagem.getMedia().getFirst().getDataAsByteArray();
            if (audio.length == 0) {
                throw falhaDeAudio();
            }
            return audio;
        } catch (OpenAIException e) {
            throw new ServicoIaIndisponivelException(e);
        }
    }

    private static String normalizar(String texto) {
        return texto == null ? "" : texto.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    private static ServicoIaIndisponivelException falhaDeAudio() {
        return new ServicoIaIndisponivelException(
                new IllegalStateException("Áudio do saldo ausente ou transcrição divergente."));
    }
}
