package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.OpenAIException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import dio.spring.speech.infrastructure.ai.SintetizadorVoz;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions.AudioParameters;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class OpenAiSintetizadorVoz implements SintetizadorVoz {
    private final ChatModel modelo;
    private final String modeloAudio;

    public OpenAiSintetizadorVoz(
            ChatModel modelo,
            @Value("${app.saldo.audio.model}") String modeloAudio
    ) {
        this.modelo = modelo;
        this.modeloAudio = modeloAudio;
    }

    private static String normalizar(String texto) {
        return texto == null ? "" : texto.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    private static ServicoIaIndisponivelException falhaDeAudio(String motivo) {
        return new ServicoIaIndisponivelException(new IllegalStateException(motivo));
    }

    @Override
    public byte[] sintetizar(String texto) {
        var opcoes = OpenAiChatOptions.builder()
                .model(modeloAudio)
                .outputModalities(List.of("text", "audio"))
                .outputAudio(new AudioParameters(AudioParameters.Voice.NOVA,
                        AudioParameters.AudioResponseFormat.MP3))
                .build();
        var prompt = new Prompt("""
                Leia somente a frase a seguir, palavra por palavra,
                em português do Brasil, com voz natural e ritmo
                ligeiramente acelerado, aproximadamente 15% mais rápido
                que uma conversa normal.
                Mantenha a clareza na pronúncia dos valores monetários.
                Evite pausas prolongadas.
                Não acrescente nada.
                
                """ + texto, opcoes);
        try {
            var resposta = modelo.call(prompt);
            if (resposta.getResult() == null) {
                throw falhaDeAudio("O serviço não retornou um resultado de síntese.");
            }
            var mensagem = resposta.getResult().getOutput();
            if (mensagem.getMedia().isEmpty()) {
                throw falhaDeAudio("A resposta não contém áudio.");
            }
            var transcricao = normalizar(mensagem.getText());
            if (transcricao.isEmpty()) {
                throw falhaDeAudio("A resposta não contém a transcrição do áudio.");
            }
            if (!normalizar(texto).equals(transcricao)) {
                throw falhaDeAudio("A transcrição diverge do texto enviado para síntese.");
            }
            byte[] audio = mensagem.getMedia().getFirst().getDataAsByteArray();
            if (audio.length == 0) {
                throw falhaDeAudio("O áudio recebido está vazio.");
            }
            return audio;
        } catch (OpenAIException e) {
            throw new ServicoIaIndisponivelException(e);
        }
    }
}
