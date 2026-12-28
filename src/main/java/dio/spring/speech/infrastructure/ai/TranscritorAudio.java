package dio.spring.speech.infrastructure.ai;

import org.springframework.core.io.Resource;

public interface TranscritorAudio {
    String transcrever(Resource audio);
}
