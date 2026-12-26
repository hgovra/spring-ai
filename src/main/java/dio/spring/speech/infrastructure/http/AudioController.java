package dio.spring.speech.infrastructure.http;

import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Profile("diagnostico")
@RestController
@RequestMapping("/audios")
public class AudioController {

    private final TranscritorAudio transcritor;

    public AudioController(TranscritorAudio transcritor) {
        this.transcritor = transcritor;
    }

    @PostMapping(
            value = "/transcrever",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String transcrever(
            @RequestParam("arquivo") MultipartFile arquivo
    ) {
        if (arquivo.isEmpty()) {
            throw new RegraDeNegocioException(
                    "O arquivo de áudio está vazio."
            );
        }

        return transcritor.transcrever(arquivo.getResource());
    }
}