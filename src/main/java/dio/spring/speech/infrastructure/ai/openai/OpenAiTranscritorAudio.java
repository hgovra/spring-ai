package dio.spring.speech.infrastructure.ai.openai;

import com.openai.errors.BadRequestException;
import com.openai.errors.OpenAIException;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class OpenAiTranscritorAudio implements TranscritorAudio {

    private final TranscriptionModel transcriptionModel;

    public OpenAiTranscritorAudio(
            TranscriptionModel transcriptionModel
    ) {
        this.transcriptionModel = transcriptionModel;
    }

    @Override
    public String transcrever(Resource audio) {
        try {
            return transcriptionModel.transcribe(audio);
        } catch (BadRequestException e) {
            throw new RegraDeNegocioException("O áudio não pôde ser processado. Verifique o formato.");
        } catch (OpenAIException e) {
            throw new ServicoIaIndisponivelException(e);
        }
    }
}
