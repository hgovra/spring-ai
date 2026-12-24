package dio.spring.speech.infrastructure.ai;

import com.openai.errors.BadRequestException;
import com.openai.errors.OpenAIException;
import dio.spring.speech.domain.RegraDeNegocioException;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class TranscritorAudio {

    private final TranscriptionModel transcriptionModel;

    public TranscritorAudio(
            TranscriptionModel transcriptionModel
    ) {
        this.transcriptionModel = transcriptionModel;
    }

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