package dio.spring.speech.infrastructure.ai;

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
        return transcriptionModel.transcribe(audio);
    }
}