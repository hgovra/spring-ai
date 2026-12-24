package dio.spring.speech.infrastructure.http;

import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class PreparadorOperacaoPorAudio {

    private final TranscritorAudio transcritor;
    private final InterpretadorOperacao interpretador;
    private final ValidadorOperacaoInterpretada validador;

    public PreparadorOperacaoPorAudio(
            TranscritorAudio transcritor,
            InterpretadorOperacao interpretador,
            ValidadorOperacaoInterpretada validador
    ) {
        this.transcritor = transcritor;
        this.interpretador = interpretador;
        this.validador = validador;
    }

    public OperacaoRequest preparar(Resource audio) {
        String texto = transcritor.transcrever(audio);

        if (texto == null || texto.isBlank()) {
            throw new RegraDeNegocioException(
                    "Não foi possível identificar uma fala no áudio."
            );
        }

        var operacao = interpretador.interpretar(texto);

        return validador.validar(operacao);
    }
}